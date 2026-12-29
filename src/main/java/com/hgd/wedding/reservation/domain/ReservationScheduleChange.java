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
import jakarta.persistence.Table;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 예약 일정 변경 요청과 기록 (12/28 합의). 부분 유니크 인덱스는 db/local/partial-index.sql에 있다. */
@Entity
@Table(
	name = "reservation_schedule_change",
	schema = "reservation",
	indexes = {
		@Index(name = "idx_reservation_schedule_change_reservation_id", columnList = "reservation_id"),
		@Index(name = "idx_reservation_schedule_change_status_created_at", columnList = "status, created_at")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReservationScheduleChange extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "reservation_id", nullable = false)
	private Reservation reservation;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ReservationScheduleChangeRequester requestedBy;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "from_slot_id", nullable = false)
	private Slot fromSlot;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "to_slot_id", nullable = false)
	private Slot toSlot;

	private String reason;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ReservationScheduleChangeStatus status;

	private String rejectReason;

	private LocalDateTime processedAt;

}
