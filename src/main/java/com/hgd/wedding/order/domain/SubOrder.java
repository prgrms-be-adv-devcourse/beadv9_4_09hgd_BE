package com.hgd.wedding.order.domain;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 하위 주문. 주문 상품마다 하나이며, 결제 전에 주문서와 함께 만든다. */
@Entity
@Table(
	name = "sub_order",
	schema = "orders",
	uniqueConstraints = @UniqueConstraint(name = "uk_sub_order_order_item_id", columnNames = "order_item_id"),
	indexes = {
		@Index(name = "idx_sub_order_member_id_status", columnList = "member_id, status"),
		@Index(name = "idx_sub_order_seller_id_status", columnList = "seller_id, status"),
		@Index(name = "idx_sub_order_groupbuy_id_status", columnList = "groupbuy_id, status")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SubOrder extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_item_id", nullable = false)
	private OrderItem orderItem;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private OrderItemType itemType;

	@Column(nullable = false)
	private Long memberId;

	@Column(nullable = false)
	private Long sellerId;

	/** 주문 당시 업체명. 주문서를 만들 때 회원 도메인에서 받아 저장하고, 이후 업체명이 바뀌어도 고치지 않는다. */
	@Column(nullable = false, length = 100)
	private String sellerNameSnapshot;

	@Column(nullable = false)
	private Long productId;

	private Long groupbuyId;

	/** 예약 ID. 결제가 끝나 예약이 확정된 뒤 채우므로 그 전에는 NULL. */
	private Long reservationId;

	@Column(nullable = false, length = 100)
	private String productNameSnapshot;

	@Column(nullable = false)
	private long amount;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal feeRateSnapshot;

	@Column(nullable = false)
	private LocalDateTime slotStartAtSnapshot;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SubOrderStatus status;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'NONE'")
	@Column(nullable = false, length = 30)
	private SubOrderRefundStatus refundStatus = SubOrderRefundStatus.NONE;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal penaltyRate = BigDecimal.ZERO;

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

	private LocalDateTime memberDoneAt;

	@Builder.Default
	@ColumnDefault("false")
	@Column(nullable = false)
	private boolean isAutoConfirmed = false;

	private Long settlementId;

	private LocalDateTime settledAt;

}
