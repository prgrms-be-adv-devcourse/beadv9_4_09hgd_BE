package com.hgd.wedding.notification.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 사용자 알림함의 알림 한 건. */
@Entity
@Table(
	name = "notification",
	schema = "notification",
	uniqueConstraints = @UniqueConstraint(name = "uk_notification_event_id", columnNames = "event_id"),
	indexes = @Index(name = "idx_notification_member_id_is_read_created_at", columnList = "member_id, is_read, created_at")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Notification extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String eventId;

	@Column(nullable = false)
	private Long memberId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private NotificationType type;

	@Column(nullable = false, length = 100)
	private String title;

	@Column(nullable = false)
	private String content;

	@Column(length = 30)
	private String referenceType;

	private Long referenceId;

	@Builder.Default
	@ColumnDefault("false")
	@Column(nullable = false)
	private boolean isRead = false;

	private LocalDateTime readAt;

}
