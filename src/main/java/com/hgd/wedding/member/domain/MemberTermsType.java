package com.hgd.wedding.member.domain;

public enum MemberTermsType {

	/** 서비스 이용약관(필수) */
	SERVICE_TERMS,
	/** 개인정보 처리방침 확인(필수) */
	PRIVACY_POLICY,
	/** 만 14세 이상 확인(필수) */
	AGE_OVER_14,
	/** 개인정보 제3자 제공 동의(필수). 확정된 예약의 업체에게 이름과 휴대폰 번호를 주는 것에 대한 동의(A13) */
	THIRD_PARTY_PROVISION,
	/** 마케팅 정보 수신(선택) */
	MARKETING

}
