package com.hgd.wedding.order.domain;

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

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 주문서 안의 상품 하나. */
@Entity
@Table(name = "checkout_item")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CheckoutItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "checkout_id", nullable = false)
	private Checkout checkout;

	@Column(nullable = false)
	private Long cartItemId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ItemType itemType;

	@Column(nullable = false)
	private Long productId;

	private Long groupBuyId;

	@Column(nullable = false)
	private Long sellerId;

	@Column(nullable = false, length = 100)
	private String productName;

	@Column(nullable = false)
	private long price;

	@Column(nullable = false)
	private int feeRate;

	@Column(nullable = false)
	private Long slotId;

	@Column(nullable = false)
	private LocalDateTime slotStartAt;

	/** 슬롯 선점 ID. 주문서를 먼저 저장하고 선점한 뒤 채우므로 그 전에는 NULL. */
	private Long holdId;

}
