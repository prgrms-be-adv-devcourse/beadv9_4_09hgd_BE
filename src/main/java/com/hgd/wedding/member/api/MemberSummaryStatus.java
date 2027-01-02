package com.hgd.wedding.member.api;

/** 회원 조회 결과의 상태. 다른 도메인에 공개하는 값이며, 회원 도메인의 MemberStatus와 이름이 같아야 한다. */
public enum MemberSummaryStatus {
	/** 정상 */
	ACTIVE,
	/** 이용 정지 */
	SUSPENDED,
	/** 탈퇴 */
	WITHDRAWN
}
