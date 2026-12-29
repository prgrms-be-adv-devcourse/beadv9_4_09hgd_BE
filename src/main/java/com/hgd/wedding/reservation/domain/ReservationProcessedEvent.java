package com.hgd.wedding.reservation.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 이벤트 중복 처리 기록 (같은 이벤트는 한 번만). */
@Entity
@Table(
	name = "reservation_processed_event",
	schema = "reservation",
	uniqueConstraints = @UniqueConstraint(name = "uk_reservation_processed_event_event_id_event_type", columnNames = {"event_id", "event_type"})
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReservationProcessedEvent extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String eventId;

	@Column(nullable = false, length = 50)
	private String eventType;

	@Column(nullable = false)
	private LocalDateTime processedAt;

}
