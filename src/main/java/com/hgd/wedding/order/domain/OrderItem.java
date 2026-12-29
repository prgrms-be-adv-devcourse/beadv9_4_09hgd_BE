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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 주문서 안의 상품 하나. */
@Entity
@Table(name = "order_item", schema = "orders")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderItem extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;

	@Column(nullable = false)
	private Long cartItemId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private OrderItemType itemType;

	@Column(nullable = false)
	private Long productId;

	private Long groupbuyId;

	@Column(nullable = false)
	private Long sellerId;

	/** 주문 당시 업체명. 주문서를 만들 때 회원 도메인에서 받아 저장하고, 이후 업체명이 바뀌어도 고치지 않는다. */
	@Column(nullable = false, length = 100)
	private String sellerNameSnapshot;

	@Column(nullable = false, length = 100)
	private String productNameSnapshot;

	@Column(nullable = false)
	private long priceAmountSnapshot;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal feeRateSnapshot;

	@Column(nullable = false)
	private Long slotId;

	@Column(nullable = false)
	private LocalDateTime slotStartAtSnapshot;

	/** 슬롯 선점 ID. 주문서를 먼저 저장하고 선점한 뒤 채우므로 그 전에는 NULL. */
	private Long slotHoldId;

}
