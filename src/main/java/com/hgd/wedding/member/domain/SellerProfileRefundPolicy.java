package com.hgd.wedding.member.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 업체의 위약금 규정 구간(D7, D8). 구간 하나에 한 줄이다. */
@Entity
@Table(
	name = "seller_profile_refund_policy",
	schema = "member",
	uniqueConstraints = @UniqueConstraint(
		name = "uk_seller_profile_refund_policy_seller_profile_id_days_before",
		columnNames = {"seller_profile_id", "days_before"}
	)
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SellerProfileRefundPolicy extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "seller_profile_id", nullable = false)
	private SellerProfile sellerProfile;

	/** 이용일까지 남은 날. 남은 날이 이 값 이상이면 적용하고, 여러 구간이 맞으면 가장 긴 구간을 쓴다. */
	@Column(nullable = false)
	private int daysBefore;

	/** 위약금 비율(%). 입력은 0~100 정수만 받는다(D8). */
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal penaltyRate;

}
