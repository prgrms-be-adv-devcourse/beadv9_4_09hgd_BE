package com.hgd.wedding.member.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 가입 전 이메일 인증 코드(세미). */
@Entity
@Table(
	name = "member_email_verification",
	schema = "member",
	indexes = @Index(name = "idx_member_email_verification_email_created_at", columnList = "email, created_at")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MemberEmailVerification extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String email;

	@Column(nullable = false, length = 64)
	private String codeHash;

	@Column(nullable = false)
	private LocalDateTime expiresAt;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private int attemptCount = 0;

	private LocalDateTime verifiedAt;

}
