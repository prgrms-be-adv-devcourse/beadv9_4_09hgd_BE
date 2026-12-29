package com.hgd.wedding.settlement.domain;

public enum SettlementPayoutStatus {

	/** 지급 요청함, 결과 대기 */
	REQUESTED,
	/** 판매자 계좌로 송금 완료 */
	COMPLETED,
	/** PG 거절 또는 송금 실패 */
	FAILED

}
