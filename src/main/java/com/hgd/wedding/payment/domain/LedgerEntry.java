package com.hgd.wedding.payment.domain;

import com.hgd.wedding.common.domain.BaseCreatedEntity;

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
	name = "ledger_entry",
	indexes = {
		@Index(name = "idx_ledger_wallet_created", columnList = "wallet_id, created_at"),
		@Index(name = "idx_ledger_request", columnList = "request_id"),
		@Index(name = "idx_ledger_hold", columnList = "hold_id"),
		@Index(name = "idx_ledger_charge", columnList = "charge_id"),
		@Index(name = "idx_ledger_withdrawal", columnList = "withdrawal_id")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LedgerEntry extends BaseCreatedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "wallet_id", nullable = false)
	private Wallet wallet;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "request_id", nullable = false)
	private PaymentRequest request;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "hold_id")
	private Hold hold;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "charge_id")
	private Charge charge;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "withdrawal_id")
	private Withdrawal withdrawal;

	private Long subOrderId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private LedgerEntryType type;

	@Column(nullable = false)
	private long amount;

	@Column(nullable = false)
	private long availableAfter;

	@Column(nullable = false)
	private long heldAfter;

}
