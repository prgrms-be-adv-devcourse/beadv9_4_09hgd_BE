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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 발급한 Refresh Token. 원문은 저장하지 않고 해시만 저장한다(B1). */
@Entity
@Table(
	name = "member_refresh_token",
	schema = "member",
	uniqueConstraints = @UniqueConstraint(name = "uk_member_refresh_token_token_hash", columnNames = "token_hash"),
	indexes = @Index(name = "idx_member_refresh_token_member_id", columnList = "member_id")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MemberRefreshToken extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@Column(nullable = false, length = 64)
	private String tokenHash;

	@Column(nullable = false)
	private LocalDateTime expiresAt;

	/** 폐기 시각. 재발급으로 새 토큰과 교체되면 남긴다. 다시 쓰이면 탈취로 의심할 수 있게, 교체할 때 행을 지우지 않는다. */
	private LocalDateTime revokedAt;

	/** 만료됐는지. 만료 시각이 되는 순간부터 만료로 본다. */
	public boolean isExpired(LocalDateTime now) {
		return !now.isBefore(expiresAt);
	}

	/** 이미 새 토큰으로 교체되어 폐기됐는지. */
	public boolean isRevoked() {
		return revokedAt != null;
	}

	/** 토큰을 폐기한다. 이미 폐기됐으면 처음 폐기한 시각을 그대로 둔다. */
	public void revoke(LocalDateTime now) {
		if (isRevoked()) {
			return;
		}
		revokedAt = now;
	}

}
