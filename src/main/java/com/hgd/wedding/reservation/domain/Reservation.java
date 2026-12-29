package com.hgd.wedding.reservation.domain;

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

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 예약. 부분 유니크 인덱스는 db/local/partial-index.sql에 있다. */
@Entity
@Table(
	name = "reservation",
	schema = "reservation",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_reservation_slot_hold_id", columnNames = "slot_hold_id"),
		@UniqueConstraint(name = "uk_reservation_order_item_id", columnNames = "order_item_id")
	},
	indexes = {
		@Index(name = "idx_reservation_slot_id", columnList = "slot_id"),
		@Index(name = "idx_reservation_member_id_status", columnList = "member_id, status"),
		@Index(name = "idx_reservation_seller_id_status", columnList = "seller_id, status"),
		@Index(name = "idx_reservation_product_id_status", columnList = "product_id, status"),
		@Index(name = "idx_reservation_status_service_completed_at", columnList = "status, service_completed_at")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Reservation extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "slot_id", nullable = false)
	private Slot slot;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "slot_hold_id", nullable = false)
	private SlotHold slotHold;

	private Long groupbuyId;

	@Column(nullable = false)
	private Long memberId;

	@Column(nullable = false)
	private Long sellerId;

	@Column(nullable = false)
	private Long productId;

	@Column(nullable = false)
	private Long orderItemId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ReservationStatus status;

	@Column(nullable = false)
	private LocalDateTime confirmedAt;

	private LocalDateTime serviceCompletedAt;

	private LocalDateTime completedAt;

	private LocalDateTime canceledAt;

	@Column(length = 100)
	private String cancelReason;

}
