package com.hgd.wedding.order.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 주문 도메인이 처리한 수신 이벤트. */
@Entity
@Table(name = "processed_event")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderProcessedEvent {

	@Id
	@Column(nullable = false, length = 100)
	private String eventId;

	@Column(nullable = false, length = 50)
	private String eventType;

	@Column(nullable = false)
	private LocalDateTime processedAt;

}
