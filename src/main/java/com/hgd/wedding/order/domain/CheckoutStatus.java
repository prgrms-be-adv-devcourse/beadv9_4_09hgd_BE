package com.hgd.wedding.order.domain;

public enum CheckoutStatus {

	/** 선점 중, 결제 대기 */
	HELD,
	/** 결제 완료 */
	PAID,
	/** 선점 시간 만료 */
	EXPIRED,
	/** 결제 화면에서 나가기 */
	CANCELED

}
