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

/** 참여 주문 상태 변경 이력. */
@Entity
@Table(name = "order_history")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "participation_order_id", nullable = false)
	private ParticipationOrder participationOrder;

	@Enumerated(EnumType.STRING)
	@Column(length = 30)
	private ParticipationOrderStatus fromStatus;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ParticipationOrderStatus toStatus;

	private String reason;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ChangedBy changedBy;

	@Column(nullable = false)
	private LocalDateTime changedAt;

}
