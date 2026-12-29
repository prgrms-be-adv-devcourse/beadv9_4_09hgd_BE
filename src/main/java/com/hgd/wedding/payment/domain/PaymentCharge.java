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

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 충전·카드 결제. */
@Entity
@Table(
	name = "payment_charge",
	schema = "payment",
	uniqueConstraints = @UniqueConstraint(name = "uk_payment_charge_pg_order_id", columnNames = "pg_order_id"),
	indexes = {
		@Index(name = "idx_payment_charge_wallet_id", columnList = "wallet_id"),
		@Index(name = "idx_payment_charge_order_id", columnList = "order_id"),
		@Index(name = "idx_payment_charge_status_created_at", columnList = "status, created_at")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentCharge extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "wallet_id", nullable = false)
	private Wallet wallet;

	private Long orderId;

	@Column(nullable = false, length = 64)
	private String pgOrderId;

	@Column(length = 512)
	private String pgPaymentKey;

	@Column(nullable = false)
	private long amount;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long withdrawnAmount = 0;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'READY'")
	@Column(nullable = false, length = 30)
	private PaymentChargeStatus status = PaymentChargeStatus.READY;

	@Column(length = 100)
	private String failureCode;

	private LocalDateTime approvedAt;

}
