package com.hgd.wedding.order.domain;

public enum ParticipationOrderStatus {

	/** 결제 완료, 공동구매 마감 전 (공동구매 상품만) */
	RESERVED,
	/** 공동구매 성사, 또는 일반 상품 결제 완료 */
	CONFIRMED,
	/** 공동구매 무산 */
	CANCELED_FAILED_GROUPBUY,
	/** 고객 취소 */
	CANCELED_BY_CUSTOMER,
	/** 업체 취소 */
	CANCELED_BY_SELLER,
	/** 업체 이용 완료 처리 */
	SELLER_DONE,
	/** 고객 이용확정 (또는 7일 후 자동 확정) */
	USER_DONE,
	/** 정산 완료 */
	SETTLED

}
