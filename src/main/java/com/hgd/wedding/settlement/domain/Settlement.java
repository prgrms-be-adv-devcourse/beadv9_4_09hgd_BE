package com.hgd.wedding.settlement.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 정산서. */
@Entity
@Table(
	name = "settlement",
	schema = "settlement",
	uniqueConstraints = @UniqueConstraint(name = "uk_settlement_seller_id_settlement_date", columnNames = {"seller_id", "settlement_date"})
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Settlement extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long sellerId;

	@Column(nullable = false)
	private LocalDate settlementDate;

	@Column(nullable = false)
	private int itemCount;

	@Column(nullable = false)
	private long totalSaleAmount;

	@Column(nullable = false)
	private long totalFeeAmount;

	@Column(nullable = false)
	private long totalPayoutAmount;

	@Column(nullable = false)
	private LocalDateTime issuedAt;

}
