package com.hgd.wedding.payment.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 지갑. */
@Entity
@Table(
	name = "wallet",
	schema = "payment",
	uniqueConstraints = @UniqueConstraint(name = "uk_wallet_member_id", columnNames = "member_id")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Wallet extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long memberId;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long availableAmount = 0;

	@Builder.Default
	@ColumnDefault("0")
	@Column(nullable = false)
	private long heldAmount = 0;

	@Version
	@ColumnDefault("0")
	@Column(nullable = false)
	private Long version;

}
