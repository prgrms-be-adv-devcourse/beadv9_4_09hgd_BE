package com.hgd.wedding.order.domain;

public enum SubOrderRefundStatus {

	NONE,
	/** 1차는 예치금 동기 환불이라 NONE / COMPLETED만 사용 */
	COMPLETED

}
