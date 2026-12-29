package com.hgd.wedding.member.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 탈퇴 회원 개인정보 분리 보존(G2, 기능 No.68). */
@Entity
@Table(
	name = "member_withdrawal_archive",
	schema = "member",
	uniqueConstraints = @UniqueConstraint(name = "uk_member_withdrawal_archive_member_id", columnNames = "member_id"),
	indexes = @Index(name = "idx_member_withdrawal_archive_retention_expires_at", columnList = "retention_expires_at")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MemberWithdrawalArchive extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String email;

	private String phoneNumber;

	@Column(nullable = false)
	private LocalDateTime withdrawnAt;

	@Column(nullable = false)
	private LocalDateTime retentionExpiresAt;

}
