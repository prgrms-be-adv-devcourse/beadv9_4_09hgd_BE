package com.hgd.wedding.product.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 지역. */
@Entity
@Table(
	name = "product_region",
	schema = "product",
	uniqueConstraints = @UniqueConstraint(name = "uk_product_region_sigungu_code", columnNames = "sigungu_code"),
	indexes = @Index(name = "idx_product_region_sido_code_sigungu_code", columnList = "sido_code, sigungu_code")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductRegion extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 2)
	private String sidoCode;

	@Column(nullable = false, length = 100)
	private String sidoName;

	@Column(nullable = false, length = 5)
	private String sigunguCode;

	@Column(nullable = false, length = 100)
	private String sigunguName;

}
