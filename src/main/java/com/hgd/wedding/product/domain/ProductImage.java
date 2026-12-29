package com.hgd.wedding.product.domain;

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

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 상품 이미지. */
@Entity
@Table(
	name = "product_image",
	schema = "product",
	uniqueConstraints = @UniqueConstraint(name = "uk_product_image_product_image_file_id", columnNames = "product_image_file_id"),
	indexes = @Index(name = "idx_product_image_product_id_role_sort_order", columnList = "product_id, role, sort_order")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductImage extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_image_file_id", nullable = false)
	private ProductImageFile productImageFile;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ProductImageRole role;

	@Column(nullable = false)
	private int sortOrder;

}
