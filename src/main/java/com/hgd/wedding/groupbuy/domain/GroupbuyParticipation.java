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
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공구 참여. */
@Entity
@Table(
	name = "groupbuy_participation",
	schema = "groupbuy",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_groupbuy_participation_groupbuy_id_member_id", columnNames = {"groupbuy_id", "member_id"}),
		@UniqueConstraint(name = "uk_groupbuy_participation_order_item_id", columnNames = "order_item_id"),
		@UniqueConstraint(name = "uk_groupbuy_participation_reservation_id", columnNames = "reservation_id")
	},
	indexes = @Index(name = "idx_groupbuy_participation_member_id_status", columnList = "member_id, status")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GroupbuyParticipation extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "groupbuy_id", nullable = false)
	private Groupbuy groupbuy;

	@Column(nullable = false)
	private Long memberId;

	@Column(nullable = false)
	private Long orderItemId;

	@Column(nullable = false)
	private Long reservationId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private GroupbuyParticipationStatus status;

	@Column(nullable = false)
	private LocalDateTime joinedAt;

	private LocalDateTime canceledAt;

}
