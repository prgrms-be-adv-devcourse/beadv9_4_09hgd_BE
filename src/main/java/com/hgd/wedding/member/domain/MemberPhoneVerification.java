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

/** 휴대폰 번호 인증번호(A9). 회원가입과 휴대폰 번호 변경이 함께 쓴다. */
@Entity
@Table(
	name = "member_phone_verification",
	schema = "member",
	indexes = @Index(
		name = "idx_member_phone_verification_phone_number_hash_created_at",
		columnList = "phone_number_hash, created_at"
	)
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MemberPhoneVerification extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** 휴대폰 번호의 HMAC-SHA256 해시. Member.phoneNumberHash와 같은 방식이며 번호 원문은 저장하지 않는다. */
	@Column(nullable = false, length = 64)
	private String phoneNumberHash;

	/** 6자리 인증번호의 해시. 원문은 저장하지 않는다. */
	@Column(nullable = false, length = 64)
	private String codeHash;

	/** 만료 시각. 발급하고 5분 뒤(A9) */
	@Column(nullable = false)
	private LocalDateTime expiresAt;

	/** 인증번호 입력 횟수. 5회를 넘으면 새 인증번호를 받아야 한다(A9). */
	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private int attemptCount = 0;

	/** 인증 성공 시각. 이때부터 30분 안에 가입하거나 번호를 바꿔야 한다(A9). */
	private LocalDateTime verifiedAt;

}
