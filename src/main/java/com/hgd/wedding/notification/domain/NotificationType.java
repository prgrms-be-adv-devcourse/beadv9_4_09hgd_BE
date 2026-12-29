package com.hgd.wedding.notification.domain;

public enum NotificationType {

	ORDER_RESERVED,
	GROUP_BUY_SUCCESS,
	GROUP_BUY_FAILED,
	CANCELED_BY_SELLER,
	CANCELED_BY_CUSTOMER,
	USAGE_CONFIRM_REQUEST,
	/** 업체 가입 승인 (회원·업체 도메인 이벤트) */
	SELLER_APPROVED,
	/** 업체 가입 반려 */
	SELLER_REJECTED,
	/** 상품 등록 승인 (상품·공동구매 도메인 이벤트) */
	PRODUCT_APPROVED,
	/** 상품 등록 반려 */
	PRODUCT_REJECTED

}
