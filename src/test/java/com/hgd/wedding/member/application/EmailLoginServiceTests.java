package com.hgd.wedding.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRefreshToken;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.member.domain.MemberStatus;
import com.hgd.wedding.member.domain.SellerProfile;
import com.hgd.wedding.member.domain.SellerProfileBusinessCategory;
import com.hgd.wedding.member.domain.SellerProfileStatus;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;
import com.hgd.wedding.member.infrastructure.MemberRefreshTokenRepository;
import com.hgd.wedding.member.infrastructure.MemberRepository;
import com.hgd.wedding.member.infrastructure.SellerProfileRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
import org.springframework.security.crypto.password.PasswordEncoder;

/** 이메일 로그인의 결과와, 실패했을 때도 실패 횟수가 DB에 저장되는지 확인한다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class EmailLoginServiceTests {

	private static final String EMAIL = "login@example.com";
	private static final String PASSWORD = "Passw0rd!";
	private static final String WRONG_PASSWORD = "Wrong0rd!";

	@Autowired
	private EmailLoginService emailLoginService;

	@Autowired
	private RefreshTokenGenerator refreshTokenGenerator;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private MemberRefreshTokenRepository memberRefreshTokenRepository;

	@Autowired
	private SellerProfileRepository sellerProfileRepository;

	@AfterEach
	void deleteAll() {
		memberRefreshTokenRepository.deleteAll();
		sellerProfileRepository.deleteAll();
		memberRepository.deleteAll();
	}

	@Test
	void 로그인하면_토큰을_주고_DB에는_해시만_저장한다() {
		Member member = saveMember(MemberStatus.ACTIVE);

		LoginResult result = emailLoginService.login(EMAIL, PASSWORD);

		IssuedTokens tokens = result.tokens();
		assertThat(tokens.memberId()).isEqualTo(member.getId());
		assertThat(tokens.role()).isEqualTo(MemberRole.MEMBER);
		assertThat(tokens.accessToken()).isNotBlank();
		assertThat(tokens.accessTokenExpiresIn()).isEqualTo(1800);
		assertThat(result.email()).isEqualTo(EMAIL);
		assertThat(result.sellerProfileStatus()).isNull();

		List<MemberRefreshToken> storedTokens = memberRefreshTokenRepository.findAll();
		assertThat(storedTokens).hasSize(1);
		assertThat(storedTokens.getFirst().getTokenHash())
			.isEqualTo(refreshTokenGenerator.hash(tokens.refreshToken()))
			.isNotEqualTo(tokens.refreshToken());
		assertThat(storedTokens.getFirst().getExpiresAt())
			.isBetween(LocalDateTime.now().plusDays(14).minusMinutes(1), LocalDateTime.now().plusDays(14));
	}

	@Test
	void 로그인하면_실패_기록을_비우고_마지막_로그인_시각을_남긴다() {
		Member member = saveMember(MemberStatus.ACTIVE);
		failLogin(4);

		emailLoginService.login(EMAIL, PASSWORD);

		Member found = find(member);
		assertThat(found.getFailedLoginCount()).isZero();
		assertThat(found.getLastLoginFailedAt()).isNull();
		assertThat(found.getLastLoginAt()).isNotNull();
	}

	@Test
	void 판매자_신청을_한_회원은_신청_상태도_함께_받는다() {
		saveSellerProfile(saveMember(MemberStatus.ACTIVE));

		LoginResult result = emailLoginService.login(EMAIL, PASSWORD);

		assertThat(result.sellerProfileStatus()).isEqualTo(SellerProfileStatus.PENDING);
	}

	@Test
	void 비밀번호가_틀려_예외가_나도_실패_횟수가_저장된다() {
		Member member = saveMember(MemberStatus.ACTIVE);

		assertThat(loginError(EMAIL, WRONG_PASSWORD)).isEqualTo(MemberErrorCode.AUTH_INVALID_CREDENTIALS);

		Member found = find(member);
		assertThat(found.getFailedLoginCount()).isEqualTo(1);
		assertThat(found.getLastLoginFailedAt()).isNotNull();
	}

	@Test
	void 다섯_번째_실패는_바로_잠겼다고_알리고_비밀번호가_맞아도_거부한다() {
		Member member = saveMember(MemberStatus.ACTIVE);
		failLogin(4);

		assertThat(loginError(EMAIL, WRONG_PASSWORD)).isEqualTo(MemberErrorCode.AUTH_LOGIN_TEMPORARILY_LOCKED);
		assertThat(loginError(EMAIL, PASSWORD)).isEqualTo(MemberErrorCode.AUTH_LOGIN_TEMPORARILY_LOCKED);

		Member found = find(member);
		assertThat(found.getFailedLoginCount()).isEqualTo(5);
		assertThat(found.getLockExpiresAt()).isAfter(LocalDateTime.now().plusMinutes(9));
		assertThat(memberRefreshTokenRepository.count()).isZero();
	}

	@Test
	void 없는_이메일과_탈퇴_회원은_비밀번호가_틀렸을_때와_같은_응답을_받는다() {
		Member withdrawn = saveMember(MemberStatus.WITHDRAWN);

		assertThat(loginError("nobody@example.com", PASSWORD)).isEqualTo(MemberErrorCode.AUTH_INVALID_CREDENTIALS);
		assertThat(loginError(EMAIL, PASSWORD)).isEqualTo(MemberErrorCode.AUTH_INVALID_CREDENTIALS);
		assertThat(loginError(EMAIL, WRONG_PASSWORD)).isEqualTo(MemberErrorCode.AUTH_INVALID_CREDENTIALS);
		assertThat(find(withdrawn).getFailedLoginCount()).isZero();
	}

	@Test
	void 정지_회원은_비밀번호가_맞을_때만_정지됐다고_알린다() {
		Member suspended = saveMember(MemberStatus.SUSPENDED);

		assertThat(loginError(EMAIL, WRONG_PASSWORD)).isEqualTo(MemberErrorCode.AUTH_INVALID_CREDENTIALS);
		assertThat(loginError(EMAIL, PASSWORD)).isEqualTo(MemberErrorCode.MEMBER_SUSPENDED);

		assertThat(find(suspended).getLastLoginAt()).isNull();
		assertThat(memberRefreshTokenRepository.count()).isZero();
	}

	@Test
	void 동시에_틀려도_다섯_번째부터_모두_잠긴다() throws Exception {
		Member member = saveMember(MemberStatus.ACTIVE);

		List<MemberErrorCode> errors = loginConcurrently(10);

		assertThat(Collections.frequency(errors, MemberErrorCode.AUTH_INVALID_CREDENTIALS)).isEqualTo(4);
		assertThat(Collections.frequency(errors, MemberErrorCode.AUTH_LOGIN_TEMPORARILY_LOCKED)).isEqualTo(6);
		assertThat(find(member).getFailedLoginCount()).isEqualTo(5);
	}

	private List<MemberErrorCode> loginConcurrently(int count) throws Exception {
		CountDownLatch start = new CountDownLatch(1);
		try (ExecutorService executor = Executors.newFixedThreadPool(count)) {
			List<Future<MemberErrorCode>> futures = new ArrayList<>();
			for (int i = 0; i < count; i++) {
				futures.add(executor.submit(() -> {
					start.await();
					return loginError(EMAIL, WRONG_PASSWORD);
				}));
			}
			start.countDown();

			List<MemberErrorCode> errors = new ArrayList<>();
			for (Future<MemberErrorCode> future : futures) {
				errors.add(future.get(30, TimeUnit.SECONDS));
			}
			return errors;
		}
	}

	private void failLogin(int count) {
		for (int i = 0; i < count; i++) {
			assertThat(loginError(EMAIL, WRONG_PASSWORD)).isEqualTo(MemberErrorCode.AUTH_INVALID_CREDENTIALS);
		}
	}

	/** 로그인이 실패해야 하는 경우에 부른다. 성공하거나 다른 예외가 나면 테스트가 실패한다. */
	private MemberErrorCode loginError(String email, String password) {
		MemberException exception = catchThrowableOfType(
			MemberException.class,
			() -> emailLoginService.login(email, password)
		);
		assertThat(exception).isNotNull();
		return exception.getErrorCode();
	}

	private Member find(Member member) {
		return memberRepository.findById(member.getId()).orElseThrow();
	}

	private Member saveMember(MemberStatus status) {
		return memberRepository.save(Member.builder()
			.email(EMAIL)
			.passwordHash(passwordEncoder.encode(PASSWORD))
			.name("회원")
			.status(status)
			.build());
	}

	private void saveSellerProfile(Member member) {
		sellerProfileRepository.save(SellerProfile.builder()
			.member(member)
			.sellerName("테스트 스튜디오")
			.representativeName("대표")
			.businessRegistrationNumber("0000000000")
			.businessCategory(SellerProfileBusinessCategory.STUDIO)
			.contactPhoneNumber("test-contact")
			.address("테스트 주소")
			.appliedAt(LocalDateTime.now())
			.build());
	}

}
