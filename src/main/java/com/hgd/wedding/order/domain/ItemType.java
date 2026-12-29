package com.hgd.wedding.order.domain;

public enum ItemType {

	/** 공동구매 상품: 결제 후 RESERVED, 마감 결과로 성사·무산 */
	GROUP_BUY,
	/** 일반 상품: 결제 후 바로 CONFIRMED */
	NORMAL

}
