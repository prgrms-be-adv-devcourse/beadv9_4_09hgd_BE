package com.hgd.wedding.settlement.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 판매자 PG 정보. */
@Entity
@Table(
	name = "settlement_seller",
	schema = "settlement",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_settlement_seller_seller_id", columnNames = "seller_id"),
		@UniqueConstraint(name = "uk_settlement_seller_pg_seller_id", columnNames = "pg_seller_id")
	}
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SettlementSeller extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long sellerId;

	@Column(nullable = false, length = 100)
	private String pgSellerId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SettlementSellerStatus status;

}
