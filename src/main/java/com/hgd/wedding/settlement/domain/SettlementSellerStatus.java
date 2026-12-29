package com.hgd.wedding.settlement.domain;

public enum SettlementSellerStatus {

	/** 본인인증 전, 지급 불가 */
	APPROVAL_REQUIRED,
	/** 본인인증 완료, 일주일 1천만 원까지 지급 가능 */
	PARTIALLY_APPROVED,
	/** PG 심사 필요, 지급 불가 */
	KYC_REQUIRED,
	/** PG 심사 완료, 금액 제한 없이 지급 가능 */
	APPROVED

}
