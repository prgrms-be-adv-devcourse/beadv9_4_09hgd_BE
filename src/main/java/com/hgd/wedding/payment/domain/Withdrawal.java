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
	name = "withdrawal",
	indexes = {
		@Index(name = "idx_withdrawal_wallet", columnList = "wallet_id"),
		@Index(name = "idx_withdrawal_charge", columnList = "charge_id"),
		@Index(name = "idx_withdrawal_sub_order", columnList = "sub_order_id"),
		@Index(name = "idx_withdrawal_status_created", columnList = "status, created_at")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Withdrawal extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "wallet_id", nullable = false)
	private Wallet wallet;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "charge_id", nullable = false)
	private Charge charge;

	private Long subOrderId;

	@Column(nullable = false)
	private long amount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private WithdrawalMethod method;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'PROCESSING'")
	@Column(nullable = false, length = 20)
	private WithdrawalStatus status = WithdrawalStatus.PROCESSING;

	@Column(length = 10)
	private String bankCode;

	@Column(length = 512)
	private String accountNumber;

	@Column(length = 50)
	private String accountHolder;

	@Column(length = 100)
	private String failureCode;

	private LocalDateTime completedAt;

}
