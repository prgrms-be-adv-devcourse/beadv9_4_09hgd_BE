package com.hgd.wedding.payment.domain;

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

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 홀드. */
@Entity
@Table(
	name = "payment_hold",
	schema = "payment",
	uniqueConstraints = @UniqueConstraint(name = "uk_payment_hold_sub_order_id_installment_number", columnNames = {"sub_order_id", "installment_number"}),
	indexes = {
		@Index(name = "idx_payment_hold_wallet_id_status", columnList = "wallet_id, status"),
		@Index(name = "idx_payment_hold_order_id", columnList = "order_id"),
		@Index(name = "idx_payment_hold_seller_id", columnList = "seller_id")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentHold extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "wallet_id", nullable = false)
	private Wallet wallet;

	@Column(nullable = false)
	private Long orderId;

	@Column(nullable = false)
	private Long subOrderId;

	@Column(nullable = false)
	private Long sellerId;

	@Builder.Default
	@ColumnDefault("1")
	@Column(nullable = false)
	private int installmentNumber = 1;

	@Column(nullable = false)
	private long amount;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long capturedAmount = 0;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long penaltyAmount = 0;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long refundedAmount = 0;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private PaymentHoldStatus status;

}
