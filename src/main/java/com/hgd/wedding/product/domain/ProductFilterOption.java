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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 필터 선택지. */
@Entity
@Table(
	name = "product_filter_option",
	schema = "product",
	uniqueConstraints = @UniqueConstraint(name = "uk_product_filter_option_category_option_code", columnNames = {"category", "option_code"}),
	indexes = @Index(name = "idx_product_filter_option_product_filter_group_id_sort_order", columnList = "product_filter_group_id, sort_order")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductFilterOption extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_filter_group_id", nullable = false)
	private ProductFilterGroup productFilterGroup;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ProductCategory category;

	@Column(nullable = false, length = 50)
	private String optionCode;

	@Column(nullable = false, length = 100)
	private String label;

	private Boolean isSellerSelectable;

	private Long minPriceAmount;

	private Long maxPriceAmount;

	@Column(nullable = false)
	private int sortOrder;

}
