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

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 하위 주문 상태 변경 이력. */
@Entity
@Table(name = "sub_order_history", schema = "orders")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SubOrderHistory extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "sub_order_id", nullable = false)
	private SubOrder subOrder;

	@Enumerated(EnumType.STRING)
	@Column(length = 30)
	private SubOrderStatus fromStatus;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SubOrderStatus toStatus;

	private String reason;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SubOrderHistoryChangedBy changedBy;

	@Column(nullable = false)
	private LocalDateTime changedAt;

}
