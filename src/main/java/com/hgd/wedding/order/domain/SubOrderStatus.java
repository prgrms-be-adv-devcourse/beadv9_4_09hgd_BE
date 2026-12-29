package com.hgd.wedding.order.domain;

public enum SubOrderStatus {

	/** 결제 대기. 주문서를 만들 때의 상태 */
	PENDING_PAYMENT,
	/** 결제 실패. 결제가 거절되거나 선점 시간 안에 끝나지 않음 */
	PAYMENT_FAILED,
	/** 결제 완료, 공동구매 마감 전 (공동구매 상품만) */
	RESERVED,
	/** 공동구매 성사, 또는 일반 상품 결제 완료 */
	CONFIRMED,
	/** 공동구매 무산 */
	CANCELED_FAILED_GROUPBUY,
	/** 고객 취소 */
	CANCELED_BY_MEMBER,
	/** 업체 취소 */
	CANCELED_BY_SELLER,
	/** 업체 이용 완료 처리 */
	SELLER_DONE,
	/** 고객 이용확정 (업체 이용 완료 처리 후 8일째면 자동 확정). 정산 여부는 settled_at으로 본다 */
	MEMBER_DONE

}
