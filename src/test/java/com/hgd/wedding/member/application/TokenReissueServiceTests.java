package com.hgd.wedding.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRefreshToken;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.member.domain.MemberStatus;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;
import com.hgd.wedding.member.infrastructure.MemberRefreshTokenRepository;
import com.hgd.wedding.member.infrastructure.MemberRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/** 토큰 재발급의 결과와, 탈취가 의심될 때 토큰 삭제가 DB에 저장되는지 확인한다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TokenReissueServiceTests {

	@Autowired
	private TokenReissueService tokenReissueService;

	@Autowired
	private LogoutService logoutService;

	@Autowired
	private RefreshTokenGenerator refreshTokenGenerator;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private MemberRefreshTokenRepository memberRefreshTokenRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@AfterEach
	void deleteAll() {
		memberRefreshTokenRepository.deleteAll();
		memberRepository.deleteAll();
	}

	@Test
	void 재발급하면_두_토큰이_바뀌고_이전_토큰은_폐기된다() {
		Member member = saveMember("member@example.com");
		String oldToken = saveToken(member);

		IssuedTokens tokens = tokenReissueService.reissue(oldToken);

		assertThat(tokens.memberId()).isEqualTo(member.getId());
		assertThat(tokens.accessToken()).isNotBlank();
		assertThat(tokens.refreshToken()).isNotEqualTo(oldToken);
		assertThat(findToken(oldToken).isRevoked()).isTrue();
		assertThat(findToken(tokens.refreshToken()).isRevoked()).isFalse();
	}

	@Test
	void 폐기된_토큰이_다시_오면_그_회원의_토큰을_모두_지운다() {
		Member member = saveMember("member@example.com");
		Member other = saveMember("other@example.com");
		String oldToken = saveToken(member);
		String anotherDeviceToken = saveToken(member);
		String otherMemberToken = saveToken(other);
		String newToken = tokenReissueService.reissue(oldToken).refreshToken();

		assertThat(reissueError(oldToken)).isEqualTo(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);

		assertThat(exists(oldToken)).isFalse();
		assertThat(exists(newToken)).isFalse();
		assertThat(exists(anotherDeviceToken)).isFalse();
		assertThat(exists(otherMemberToken)).isTrue();
	}

	@Test
	void 만료되고_폐기된_토큰이_와도_그_회원의_토큰을_모두_지운다() {
		Member member = saveMember("member@example.com");
		LocalDateTime now = LocalDateTime.now();
		String expiredAndRevokedToken = saveToken(member, now.minusDays(1), now.minusDays(2));
		String validToken = saveToken(member);

		assertThat(reissueError(expiredAndRevokedToken)).isEqualTo(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);

		assertThat(exists(validToken)).isFalse();
	}

	@Test
	void 만료되기만_한_토큰은_거부하고_다른_토큰은_그대로_둔다() {
		Member member = saveMember("member@example.com");
		String expiredToken = saveToken(member, LocalDateTime.now().minusSeconds(1), null);
		String validToken = saveToken(member);

		assertThat(reissueError(expiredToken)).isEqualTo(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);

		assertThat(exists(validToken)).isTrue();
	}

	@Test
	void 판매자로_승인된_뒤_재발급하면_바뀐_역할을_받는다() {
		Member member = saveMember("member@example.com");
		String token = saveToken(member);
		update(member, "role", MemberRole.SELLER.name());

		assertThat(tokenReissueService.reissue(token).role()).isEqualTo(MemberRole.SELLER);
	}

	@Test
	void 비었거나_모르는_토큰은_거부한다() {
		assertThat(reissueError(null)).isEqualTo(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);
		assertThat(reissueError(" ")).isEqualTo(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);
		assertThat(reissueError(refreshTokenGenerator.generate())).isEqualTo(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);
	}

	@Test
	void 정지_회원과_탈퇴_회원은_재발급할_수_없다() {
		Member member = saveMember("member@example.com");
		String token = saveToken(member);

		update(member, "status", MemberStatus.SUSPENDED.name());
		assertThat(reissueError(token)).isEqualTo(MemberErrorCode.MEMBER_SUSPENDED);

		update(member, "status", MemberStatus.WITHDRAWN.name());
		assertThat(reissueError(token)).isEqualTo(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);
		assertThat(memberRefreshTokenRepository.count()).isEqualTo(1);
	}

	@Test
	void 같은_토큰으로_동시에_재발급하면_한_번만_성공한다() throws Exception {
		String token = saveToken(saveMember("member@example.com"));

		List<MemberErrorCode> results = runTogether(List.of(
			() -> tryReissue(token),
			() -> tryReissue(token)
		));

		assertThat(results).containsExactlyInAnyOrder(null, MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);
		assertThat(memberRefreshTokenRepository.count()).isZero();
	}

	/** 어느 쪽이 먼저 끝나든 정해진 결과만 나와야 한다. 순서가 매번 달라 여러 번 반복한다. */
	@Test
	void 재발급과_로그아웃이_동시에_와도_예상하지_못한_오류가_나지_않는다() throws Exception {
		Member member = saveMember("member@example.com");

		for (int i = 0; i < 20; i++) {
			memberRefreshTokenRepository.deleteAll();
			String token = saveToken(member);

			MemberErrorCode reissueResult = runTogether(List.of(
				() -> tryReissue(token),
				() -> {
					logoutService.logout(member.getId(), token);
					return null;
				}
			)).getFirst();

			assertThat(reissueResult).isIn(null, MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);
			assertThat(exists(token)).isFalse();
			assertThat(memberRefreshTokenRepository.count()).isEqualTo(reissueResult == null ? 1 : 0);
		}
	}

	/** 성공하면 null, 정해진 실패면 에러 코드를 돌려준다. 그 밖의 예외는 그대로 던져 테스트를 실패시킨다. */
	private MemberErrorCode tryReissue(String token) {
		try {
			tokenReissueService.reissue(token);
			return null;
		} catch (MemberException exception) {
			return exception.getErrorCode();
		}
	}

	private List<MemberErrorCode> runTogether(List<Callable<MemberErrorCode>> tasks) throws Exception {
		CountDownLatch start = new CountDownLatch(1);
		try (ExecutorService executor = Executors.newFixedThreadPool(tasks.size())) {
			List<Future<MemberErrorCode>> futures = new ArrayList<>();
			for (Callable<MemberErrorCode> task : tasks) {
				futures.add(executor.submit(() -> {
					start.await();
					return task.call();
				}));
			}
			start.countDown();

			List<MemberErrorCode> results = new ArrayList<>();
			for (Future<MemberErrorCode> future : futures) {
				results.add(future.get(30, TimeUnit.SECONDS));
			}
			return results;
		}
	}

	private MemberErrorCode reissueError(String token) {
		MemberException exception = catchThrowableOfType(
			MemberException.class,
			() -> tokenReissueService.reissue(token)
		);
		assertThat(exception).isNotNull();
		return exception.getErrorCode();
	}

	private Member saveMember(String email) {
		return memberRepository.save(Member.builder()
			.email(email)
			.name("회원")
			.build());
	}

	private String saveToken(Member member) {
		return saveToken(member, LocalDateTime.now().plusDays(14), null);
	}

	/** 토큰을 저장하고 원문을 돌려준다. */
	private String saveToken(Member member, LocalDateTime expiresAt, LocalDateTime revokedAt) {
		String token = refreshTokenGenerator.generate();
		memberRefreshTokenRepository.save(MemberRefreshToken.builder()
			.member(member)
			.tokenHash(refreshTokenGenerator.hash(token))
			.expiresAt(expiresAt)
			.revokedAt(revokedAt)
			.build());
		return token;
	}

	private MemberRefreshToken findToken(String token) {
		return memberRefreshTokenRepository.findByTokenHash(refreshTokenGenerator.hash(token)).orElseThrow();
	}

	private boolean exists(String token) {
		return memberRefreshTokenRepository.findByTokenHash(refreshTokenGenerator.hash(token)).isPresent();
	}

	/** 역할과 상태를 바꾸는 기능이 아직 없어 SQL로 바꾼다. */
	private void update(Member member, String column, String value) {
		jdbcTemplate.update("update member.member set " + column + " = ? where id = ?", value, member.getId());
	}

}
