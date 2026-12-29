package com.hgd.wedding.member.domain;

public enum MemberSocialProvider {

	/** 카카오. 구현 1순위. API 경로에서는 소문자(kakao)로 받음 */
	KAKAO,
	/** 네이버. 구현 2순위 */
	NAVER,
	/** 구글. 구현 3순위 (애플은 넣지 않음, 결정 필요 No.21) */
	GOOGLE

}
