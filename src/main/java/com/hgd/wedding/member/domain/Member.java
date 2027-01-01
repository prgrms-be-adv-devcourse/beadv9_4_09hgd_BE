package com.hgd.wedding.member.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Duration;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 회원. */
@Entity
@Table(
	name = "member",
	schema = "member",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_member_email", columnNames = "email"),
		@UniqueConstraint(name = "uk_member_nickname", columnNames = "nickname"),
		@UniqueConstraint(name = "uk_member_phone_number_hash", columnNames = "phone_number_hash")
	},
	indexes = @Index(name = "idx_member_role_status", columnList = "role, status")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Member extends BaseEntity {

	/** 로그인을 잠그는 연속 실패 횟수(A6) */
	private static final int MAX_LOGIN_FAILURES = 5;
	/** 로그인을 잠그는 시간(A6). 실패 횟수를 기억하는 시간도 같다. 둘이 다르면 잠금이 풀린 뒤에도 횟수가 남을 수 있다. */
	private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(10);

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String email;

	private String passwordHash;

	@Column(nullable = false, length = 100)
	private String name;

	/** 닉네임(A11). 가입할 때 필수지만 탈퇴하면 비우므로(G2) null을 허용한다. */
	@Column(length = 20)
	private String nickname;

	private String phoneNumber;

	@Column(length = 64)
	private String phoneNumberHash;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'MEMBER'")
	@Column(nullable = false, length = 30)
	private MemberRole role = MemberRole.MEMBER;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'ACTIVE'")
	@Column(nullable = false, length = 30)
	private MemberStatus status = MemberStatus.ACTIVE;

	@Builder.Default
	@ColumnDefault("false")
	@Column(nullable = false)
	private boolean isMarketingAgreed = false;

	private LocalDateTime lastLoginAt;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private int failedLoginCount = 0;

	/** 마지막 로그인 실패 시각. 실패 횟수를 10분만 기억하기 위한 값이고, 로그인에 성공하면 비운다. */
	private LocalDateTime lastLoginFailedAt;

	private LocalDateTime lockExpiresAt;

	private LocalDateTime withdrawnAt;

	@Column(columnDefinition = "text")
	private String withdrawalReason;

	/** 지금 로그인이 잠겨 있는지. 잠금 해제 시각이 되는 순간부터는 풀린 것으로 본다. */
	public boolean isLoginLocked(LocalDateTime now) {
		return lockExpiresAt != null && now.isBefore(lockExpiresAt);
	}

	/**
	 * 비밀번호가 틀렸을 때 횟수를 올리고, 5회가 되면 잠근다. 마지막 실패에서 10분이 지났으면 1부터 다시 센다.
	 * 잠긴 동안의 시도는 횟수와 시각을 바꾸지 않아, 계속 시도해도 잠금이 길어지지 않는다.
	 */
	public void recordLoginFailure(LocalDateTime now) {
		if (isLoginLocked(now)) {
			return;
		}
		if (isLastLoginFailureExpired(now)) {
			clearLoginFailures();
		}
		failedLoginCount++;
		lastLoginFailedAt = now;
		if (failedLoginCount >= MAX_LOGIN_FAILURES) {
			lockExpiresAt = now.plus(LOGIN_LOCK_DURATION);
		}
	}

	/** 로그인에 성공하면 실패 기록을 지우고 마지막 로그인 시각을 남긴다. */
	public void recordLoginSuccess(LocalDateTime now) {
		clearLoginFailures();
		lastLoginAt = now;
	}

	private boolean isLastLoginFailureExpired(LocalDateTime now) {
		return lastLoginFailedAt != null && !now.isBefore(lastLoginFailedAt.plus(LOGIN_LOCK_DURATION));
	}

	private void clearLoginFailures() {
		failedLoginCount = 0;
		lastLoginFailedAt = null;
		lockExpiresAt = null;
	}

}
