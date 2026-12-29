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
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 업로드 이미지. */
@Entity
@Table(
	name = "product_image_file",
	schema = "product",
	uniqueConstraints = @UniqueConstraint(name = "uk_product_image_file_storage_key", columnNames = "storage_key"),
	indexes = @Index(name = "idx_product_image_file_status_created_at", columnList = "status, created_at")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductImageFile extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long memberId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ProductImageFileType type;

	@Column(nullable = false)
	private String storageKey;

	@Column(nullable = false)
	private long fileSize;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'UNUSED'")
	@Column(nullable = false, length = 30)
	private ProductImageFileStatus status = ProductImageFileStatus.UNUSED;

}
