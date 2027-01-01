package com.hgd.wedding.member.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.hgd.wedding.member.api.LoginMemberRole;

import java.time.LocalDateTime;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

/** 로그인 실패 횟수와 잠금 규칙(A6)을 확인한다. */
class MemberLoginLockTests {

	private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 1, 10, 0);

	@Test
	void 다섯_번_연속_실패하면_잠긴다() {
		Member member = createMember();

		fail(member, 4, NOW);
		assertThat(member.isLoginLocked(NOW)).isFalse();

		member.recordLoginFailure(NOW);
		assertThat(member.isLoginLocked(NOW)).isTrue();
		assertThat(member.getFailedLoginCount()).isEqualTo(5);
	}

	@Test
	void 잠금은_10분이_되는_순간_풀린다() {
		Member member = createMember();
		fail(member, 5, NOW);

		assertThat(member.isLoginLocked(NOW.plusMinutes(10).minusSeconds(1))).isTrue();
		assertThat(member.isLoginLocked(NOW.plusMinutes(10))).isFalse();
	}

	@Test
	void 마지막_실패에서_9분_59초_뒤에_실패하면_이어서_센다() {
		Member member = createMember();
		fail(member, 4, NOW);
		LocalDateTime nextFailedAt = NOW.plusMinutes(10).minusSeconds(1);

		member.recordLoginFailure(nextFailedAt);

		assertThat(member.getFailedLoginCount()).isEqualTo(5);
		assertThat(member.isLoginLocked(nextFailedAt)).isTrue();
	}

	@Test
	void 마지막_실패에서_10분_뒤에_실패하면_1부터_다시_센다() {
		Member member = createMember();
		fail(member, 4, NOW);
		LocalDateTime nextFailedAt = NOW.plusMinutes(10);

		member.recordLoginFailure(nextFailedAt);

		assertThat(member.getFailedLoginCount()).isEqualTo(1);
		assertThat(member.getLastLoginFailedAt()).isEqualTo(nextFailedAt);
		assertThat(member.isLoginLocked(nextFailedAt)).isFalse();
	}

	@Test
	void 잠긴_동안_실패해도_횟수와_시각이_바뀌지_않는다() {
		Member member = createMember();
		fail(member, 5, NOW);

		member.recordLoginFailure(NOW.plusMinutes(5));

		assertThat(member.getFailedLoginCount()).isEqualTo(5);
		assertThat(member.getLastLoginFailedAt()).isEqualTo(NOW);
		assertThat(member.getLockExpiresAt()).isEqualTo(NOW.plusMinutes(10));
	}

	@Test
	void 잠금이_풀린_뒤에_실패하면_1부터_다시_센다() {
		Member member = createMember();
		fail(member, 5, NOW);
		LocalDateTime unlockedAt = NOW.plusMinutes(10);

		member.recordLoginFailure(unlockedAt);

		assertThat(member.getFailedLoginCount()).isEqualTo(1);
		assertThat(member.isLoginLocked(unlockedAt)).isFalse();
	}

	@Test
	void 로그인에_성공하면_실패_기록을_비우고_로그인_시각을_남긴다() {
		Member member = createMember();
		fail(member, 4, NOW);
		LocalDateTime loggedInAt = NOW.plusMinutes(1);

		member.recordLoginSuccess(loggedInAt);

		assertThat(member.getFailedLoginCount()).isZero();
		assertThat(member.getLastLoginFailedAt()).isNull();
		assertThat(member.getLockExpiresAt()).isNull();
		assertThat(member.getLastLoginAt()).isEqualTo(loggedInAt);
	}

	/** 토큰에는 MemberRole의 이름을 넣고 LoginMemberRole로 읽으므로, 이름이 다르면 그 역할의 회원은 로그인해도 401이 된다. */
	@Test
	void 공개하는_역할의_이름은_회원_도메인의_역할과_모두_같다() {
		String[] memberRoles = Arrays.stream(MemberRole.values()).map(Enum::name).toArray(String[]::new);

		assertThat(LoginMemberRole.values())
			.extracting(Enum::name)
			.containsExactlyInAnyOrder(memberRoles);
	}

	private void fail(Member member, int count, LocalDateTime failedAt) {
		for (int i = 0; i < count; i++) {
			member.recordLoginFailure(failedAt);
		}
	}

	private Member createMember() {
		return Member.builder()
			.email("member@example.com")
			.name("회원")
			.build();
	}

}
