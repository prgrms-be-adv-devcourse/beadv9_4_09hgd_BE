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

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 출금·카드 환불. */
@Entity
@Table(
	name = "payment_withdrawal",
	schema = "payment",
	indexes = {
		@Index(name = "idx_payment_withdrawal_wallet_id", columnList = "wallet_id"),
		@Index(name = "idx_payment_withdrawal_payment_charge_id", columnList = "payment_charge_id"),
		@Index(name = "idx_payment_withdrawal_sub_order_id", columnList = "sub_order_id"),
		@Index(name = "idx_payment_withdrawal_status_created_at", columnList = "status, created_at")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentWithdrawal extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "wallet_id", nullable = false)
	private Wallet wallet;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "payment_charge_id", nullable = false)
	private PaymentCharge paymentCharge;

	private Long subOrderId;

	@Column(nullable = false)
	private long amount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private PaymentWithdrawalMethod method;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'PROCESSING'")
	@Column(nullable = false, length = 30)
	private PaymentWithdrawalStatus status = PaymentWithdrawalStatus.PROCESSING;

	@Column(length = 10)
	private String bankCode;

	@Column(length = 512)
	private String accountNumber;

	@Column(length = 100)
	private String accountHolder;

	@Column(length = 100)
	private String failureCode;

	private LocalDateTime completedAt;

}
