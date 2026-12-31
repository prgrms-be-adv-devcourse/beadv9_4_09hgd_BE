package com.hgd.wedding.groupbuy.domain;

import java.util.Set;

public enum GroupbuyStatus {

	/** 오픈 전 (업체가 정한 open_at 전) */
	SCHEDULED,
	/** 모집 중 */
	RECRUITING,
	/** 마감 처리 중 (배치가 판정 중이거나 실패해 재처리 대기) */
	CLOSING,
	/** 성사 (최소 인원 이상) */
	SUCCEEDED,
	/** 무산 (최소 인원 미만). 이벤트로 알리면 주문이 취소와 환불 요청 */
	FAILED,
	/** 판매자가 판매 중단 (관련 결제 건 모두 취소, 12/28 합의) */
	CANCELED;

	/** 끝나지 않은 상태. uk_groupbuy_product_id_active 인덱스의 조건과 같아야 한다. */
	public static final Set<GroupbuyStatus> ACTIVE = Set.of(SCHEDULED, RECRUITING, CLOSING);

}
