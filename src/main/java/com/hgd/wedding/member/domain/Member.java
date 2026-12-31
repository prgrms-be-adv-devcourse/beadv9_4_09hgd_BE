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

	private LocalDateTime lockExpiresAt;

	private LocalDateTime withdrawnAt;

	@Column(columnDefinition = "text")
	private String withdrawalReason;

}
