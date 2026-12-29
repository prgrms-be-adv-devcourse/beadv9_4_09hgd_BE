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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 리뷰 사진. */
@Entity
@Table(
	name = "review_image",
	schema = "product",
	uniqueConstraints = @UniqueConstraint(name = "uk_review_image_product_image_file_id", columnNames = "product_image_file_id"),
	indexes = @Index(name = "idx_review_image_review_id_sort_order", columnList = "review_id, sort_order")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReviewImage extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "review_id", nullable = false)
	private Review review;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_image_file_id", nullable = false)
	private ProductImageFile productImageFile;

	@Column(nullable = false)
	private int sortOrder;

}
