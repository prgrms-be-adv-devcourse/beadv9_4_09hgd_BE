package com.hgd.wedding.reservation.domain;

public enum SlotHoldStatus {

	/** 선점 중 (expires_at 전까지만 유효) */
	ACTIVE,
	/** 결제 완료로 예약이 됨 */
	CONVERTED,
	/** 주문서 이탈·결제 실패로 풀림 */
	RELEASED,
	/** 15분 초과로 만료 */
	EXPIRED

}
