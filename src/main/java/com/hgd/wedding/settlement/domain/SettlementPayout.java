package com.hgd.wedding.settlement.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

/** 판매자 지급. 부분 유니크 인덱스는 db/local/partial-index.sql에 있다. */
@Entity
@Table(
	name = "settlement_payout",
	schema = "settlement",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_settlement_payout_payout_request_key", columnNames = "payout_request_key"),
		@UniqueConstraint(name = "uk_settlement_payout_settlement_id_attempt_count", columnNames = {"settlement_id", "attempt_count"})
	},
	indexes = @Index(name = "idx_settlement_payout_status", columnList = "status")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SettlementPayout extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "settlement_id", nullable = false)
	private Settlement settlement;

	@Column(nullable = false)
	private int attemptCount;

	@Column(nullable = false, length = 50)
	private String payoutRequestKey;

	@Column(nullable = false, length = 100)
	private String pgSellerIdSnapshot;

	@Column(length = 100)
	private String pgPayoutId;

	@Column(nullable = false)
	private long payoutAmount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SettlementPayoutStatus status;

	private String failureReason;

	@Column(nullable = false)
	private LocalDateTime requestedAt;

	private LocalDateTime completedAt;

}
