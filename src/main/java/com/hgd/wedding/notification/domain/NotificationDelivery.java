package com.hgd.wedding.notification.domain;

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

import org.hibernate.annotations.ColumnDefault;

/** 실제 발송 시도 기록. */
@Entity
@Table(name = "notification_delivery")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationDelivery {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "notification_id", nullable = false)
	private Notification notification;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private DeliveryChannel channel;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'PENDING'")
	@Column(nullable = false, length = 30)
	private DeliveryStatus status = DeliveryStatus.PENDING;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private int retryCount = 0;

	private String failReason;

	private LocalDateTime sentAt;

}
