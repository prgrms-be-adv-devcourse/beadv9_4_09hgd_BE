package com.hgd.wedding.product.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

/** 리뷰. */
@Entity
@Table(
	name = "review",
	schema = "product",
	uniqueConstraints = @UniqueConstraint(name = "uk_review_order_item_id", columnNames = "order_item_id"),
	indexes = {
		@Index(name = "idx_review_product_id_created_at", columnList = "product_id, created_at"),
		@Index(name = "idx_review_product_id_rating", columnList = "product_id, rating"),
		@Index(name = "idx_review_member_id_created_at", columnList = "member_id, created_at"),
		@Index(name = "idx_review_created_at", columnList = "created_at")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Review extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Column(nullable = false)
	private Long orderItemId;

	@Column(nullable = false)
	private Long memberId;

	@Column(nullable = false)
	private int rating;

	@Column(nullable = false, columnDefinition = "text")
	private String content;

	private LocalDateTime deletedAt;

}
