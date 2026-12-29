package com.hgd.wedding.product.domain;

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

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 상품. */
@Entity
@Table(
	name = "product",
	schema = "product",
	indexes = {
		@Index(name = "idx_product_seller_id_status", columnList = "seller_id, status"),
		@Index(name = "idx_product_status_category_created_at", columnList = "status, category, created_at"),
		@Index(name = "idx_product_status_category_base_price_amount", columnList = "status, category, base_price_amount"),
		@Index(name = "idx_product_status_region_sido_code_region_sigungu_code", columnList = "status, region_sido_code, region_sigungu_code")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long sellerId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ProductCategory category;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(nullable = false)
	private long basePriceAmount;

	@Column(nullable = false, length = 2)
	private String regionSidoCode;

	@Column(nullable = false, length = 5)
	private String regionSigunguCode;

	@Column(columnDefinition = "text")
	private String notice;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'READY'")
	@Column(nullable = false, length = 30)
	private ProductStatus status = ProductStatus.READY;

	private LocalDateTime saleStartedAt;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false, precision = 3, scale = 2)
	private BigDecimal ratingAverage = BigDecimal.ZERO;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private int reviewCount = 0;

	private LocalDateTime deletedAt;

}
