package com.hgd.wedding.settlement.domain;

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

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 정산 항목. */
@Entity
@Table(
	name = "settlement_item",
	schema = "settlement",
	uniqueConstraints = @UniqueConstraint(name = "uk_settlement_item_sub_order_id", columnNames = "sub_order_id"),
	indexes = {
		@Index(name = "idx_settlement_item_settlement_id_usage_confirmed_at_snapshot", columnList = "settlement_id, usage_confirmed_at_snapshot"),
		@Index(name = "idx_settlement_item_seller_id_settlement_id", columnList = "seller_id, settlement_id")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SettlementItem extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "settlement_id")
	private Settlement settlement;

	@Column(nullable = false)
	private Long subOrderId;

	@Column(nullable = false)
	private Long sellerId;

	@Column(nullable = false, length = 100)
	private String productNameSnapshot;

	@Column(nullable = false)
	private long saleAmountSnapshot;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal feeRate;

	@Column(nullable = false)
	private long feeAmount;

	@Column(nullable = false)
	private long payoutAmount;

	@Column(nullable = false)
	private LocalDateTime usageConfirmedAtSnapshot;

}
