package com.hgd.wedding.groupbuy.domain;

public enum GroupbuyParticipationStatus {

	/** 참여 (결제 완료, 모집 중) */
	JOINED,
	/** 공구 성사 */
	SUCCEEDED,
	/** 공구 무산. 환불과 화면 표시는 주문 상태가 기준 */
	FAILED,
	/** 참여 취소 (마감 전 취소 허용, 전액 환불, 12/28 합의) */
	CANCELED

}
