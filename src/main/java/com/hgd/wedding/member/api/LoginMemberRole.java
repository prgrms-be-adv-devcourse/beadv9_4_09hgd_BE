package com.hgd.wedding.member.api;

/** 로그인한 회원의 역할. 다른 도메인에 공개하는 값이며, 회원 도메인의 MemberRole과 이름이 같아야 한다. */
public enum LoginMemberRole {

	/** 일반 회원(구매자) */
	MEMBER,
	/** 판매자. 구매 기능 포함 */
	SELLER,
	/** 관리자 */
	ADMIN

}
