package com.hgd.wedding.reservation.domain;

public enum ReservationScheduleChangeStatus {

	/** 구매자가 요청하고 판매자 확인을 기다림 (공구 마감 후) */
	REQUESTED,
	/** 일정이 바뀜 (공구 마감 전 바로 변경, 판매자 처리) */
	CHANGED,
	/** 판매자가 거절. 예약은 원래 일정 그대로 (추천) */
	REJECTED,
	/** 기다리는 동안 예약이 취소돼 닫힘 (추천) */
	CANCELED

}
