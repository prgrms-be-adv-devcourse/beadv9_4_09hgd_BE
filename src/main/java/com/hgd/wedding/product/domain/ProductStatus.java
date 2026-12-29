package com.hgd.wedding.product.domain;

public enum ProductStatus {

	/** 판매 대기. 등록 직후, 구매자에게 비공개 */
	READY,
	/** 판매 중. 목록·검색에 노출 */
	ON_SALE,
	/** 판매중지. 새 주문은 막고 상세는 열람 가능 */
	STOPPED,
	/** 관리자 숨김. 숨김 기능 자체는 보류 */
	HIDDEN,
	/** 삭제됨(소프트 삭제) */
	DELETED

}
