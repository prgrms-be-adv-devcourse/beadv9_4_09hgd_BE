package com.hgd.wedding.groupbuy.domain;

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

/** 주문서에서 잡는 15분 선점. */
@Entity
@Table(
	name = "slot_hold",
	indexes = {
		@Index(name = "idx_slot_hold_slot_id_status", columnList = "slot_id, status"),
		@Index(name = "idx_slot_hold_groupbuy_id_status_expires_at", columnList = "groupbuy_id, status, expires_at"),
		@Index(name = "idx_slot_hold_order_id", columnList = "order_id")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SlotHold extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "slot_id", nullable = false)
	private Slot slot;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "groupbuy_id")
	private Groupbuy groupbuy;

	@Column(nullable = false)
	private Long memberId;

	@Column(nullable = false)
	private Long orderId;

	/** 주문 도메인의 checkout_item ID. */
	@Column(nullable = false)
	private Long orderItemId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SlotHoldStatus status;

	@Column(nullable = false)
	private LocalDateTime expiresAt;

	private LocalDateTime releasedAt;

}
