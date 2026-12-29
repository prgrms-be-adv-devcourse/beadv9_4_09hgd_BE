package com.hgd.wedding.cart.domain;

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

/** 장바구니 항목 (견적함 = 장바구니). */
@Entity
@Table(
	name = "cart_item",
	schema = "cart",
	uniqueConstraints = @UniqueConstraint(name = "uk_cart_item_member_id_slot_id", columnNames = {"member_id", "slot_id"}),
	indexes = @Index(name = "idx_cart_item_member_id", columnList = "member_id")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CartItem extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long memberId;

	@Column(nullable = false)
	private Long productId;

	private Long groupbuyId;

	@Column(nullable = false)
	private Long slotId;

}
