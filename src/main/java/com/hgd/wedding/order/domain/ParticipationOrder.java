package com.hgd.wedding.order.domain;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 참여 주문. */
@Entity
@Table(
	name = "participation_order",
	uniqueConstraints = @UniqueConstraint(name = "uk_participation_order_checkout_item_id", columnNames = "checkout_item_id"),
	indexes = {
		@Index(name = "idx_participation_order_member_id_status", columnList = "member_id, status"),
		@Index(name = "idx_participation_order_seller_id_status", columnList = "seller_id, status"),
		@Index(name = "idx_participation_order_group_buy_id_status", columnList = "group_buy_id, status")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ParticipationOrder extends BaseCreatedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "checkout_item_id", nullable = false)
	private CheckoutItem checkoutItem;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "checkout_id", nullable = false)
	private Checkout checkout;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ItemType itemType;

	@Column(nullable = false)
	private Long memberId;

	@Column(nullable = false)
	private Long sellerId;

	@Column(nullable = false)
	private Long productId;

	private Long groupBuyId;

	@Column(nullable = false)
	private Long reservationId;

	@Column(nullable = false, length = 100)
	private String productName;

	@Column(nullable = false)
	private long amount;

	@Column(nullable = false)
	private int feeRate;

	@Column(nullable = false)
	private LocalDateTime slotStartAt;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ParticipationOrderStatus status;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'NONE'")
	@Column(nullable = false, length = 30)
	private RefundStatus refundStatus = RefundStatus.NONE;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private int penaltyRate = 0;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long penaltyAmount = 0;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long refundAmount = 0;

	private String cancelReason;

	private LocalDateTime canceledAt;

	private LocalDateTime sellerDoneAt;

	private LocalDateTime userDoneAt;

	@Builder.Default
	@ColumnDefault("false")
	@Column(nullable = false)
	private boolean autoConfirmed = false;

	private Long settlementId;

	private LocalDateTime settledAt;

}
