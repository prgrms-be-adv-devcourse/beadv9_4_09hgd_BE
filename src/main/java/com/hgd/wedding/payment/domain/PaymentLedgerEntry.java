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

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 원장. */
@Entity
@Table(
	name = "payment_ledger_entry",
	schema = "payment",
	indexes = {
		@Index(name = "idx_payment_ledger_entry_wallet_id_created_at", columnList = "wallet_id, created_at"),
		@Index(name = "idx_payment_ledger_entry_payment_request_id", columnList = "payment_request_id"),
		@Index(name = "idx_payment_ledger_entry_payment_hold_id", columnList = "payment_hold_id"),
		@Index(name = "idx_payment_ledger_entry_payment_charge_id", columnList = "payment_charge_id"),
		@Index(name = "idx_payment_ledger_entry_payment_withdrawal_id", columnList = "payment_withdrawal_id")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentLedgerEntry extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "wallet_id", nullable = false)
	private Wallet wallet;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "payment_request_id", nullable = false)
	private PaymentRequest paymentRequest;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "payment_hold_id")
	private PaymentHold paymentHold;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "payment_charge_id")
	private PaymentCharge paymentCharge;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "payment_withdrawal_id")
	private PaymentWithdrawal paymentWithdrawal;

	private Long subOrderId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private PaymentLedgerEntryType type;

	@Column(nullable = false)
	private long amount;

	@Column(nullable = false)
	private long availableAfterAmount;

	@Column(nullable = false)
	private long heldAfterAmount;

}
