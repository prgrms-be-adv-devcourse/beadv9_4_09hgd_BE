package com.hgd.wedding.groupbuy.domain;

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

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 공동구매. 끝나지 않은 공구를 상품마다 1개로 제한하는 부분 유니크 인덱스는 db/local/partial-index.sql에 있다. */
@Entity
@Table(
	name = "groupbuy",
	schema = "groupbuy",
	indexes = {
		@Index(name = "idx_groupbuy_status_close_at", columnList = "status, close_at"),
		@Index(name = "idx_groupbuy_product_id_status", columnList = "product_id, status"),
		@Index(name = "idx_groupbuy_seller_id_status", columnList = "seller_id, status")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Groupbuy extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long productId;

	@Column(nullable = false)
	private Long sellerId;

	@Column(nullable = false)
	private long groupbuyPriceAmount;

	/** 최소 인원. 판매자가 공구를 열 때 입력하고, 진행 중에는 바꿀 수 없다. */
	@Builder.Default
	@ColumnDefault("6")
	@Column(nullable = false)
	private int minTeamCount = 6;

	/** 최대 인원. 판매자가 공구를 열 때 입력하고, 진행 중에는 바꿀 수 없다. */
	@Builder.Default
	@ColumnDefault("10")
	@Column(nullable = false)
	private int maxTeamCount = 10;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private int joinedCount = 0;

	@Column(nullable = false)
	private LocalDateTime openAt;

	@Column(nullable = false)
	private LocalDateTime closeAt;

	@Column(nullable = false)
	private LocalDate useStartDate;

	@Column(nullable = false)
	private LocalDate useEndDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private GroupbuyStatus status;

	private LocalDateTime closedAt;

}
