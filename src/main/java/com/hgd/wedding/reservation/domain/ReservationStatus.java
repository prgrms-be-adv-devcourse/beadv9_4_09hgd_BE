package com.hgd.wedding.reservation.domain;

public enum ReservationStatus {

	/** 예약 확정 (결제 후 확정) */
	CONFIRMED,
	/** 업체가 이용 완료 처리, 8일째 자동 구매 확정 대기 */
	SERVICE_COMPLETED,
	/** 구매 확정 (구매자 직접 또는 8일째 자동), 정산 대상 */
	COMPLETED,
	/** 취소 (공구 무산, 업체 사정 등) */
	CANCELED

}
