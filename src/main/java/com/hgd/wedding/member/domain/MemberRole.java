package com.hgd.wedding.member.domain;

public enum MemberRole {

	/** 일반 회원(구매자) */
	MEMBER,
	/** 판매자. 구매 기능 포함 */
	SELLER,
	/** 관리자. 회원가입으로 만들 수 없고 초기 데이터로 생성 */
	ADMIN

}
