package com.hgd.wedding.member.api;

/**
 * 구매자 연락처(F8). 확정된 예약의 업체에게 보여 줄 때만 쓴다.
 *
 * @param name 이름
 * @param phoneNumber 휴대폰 번호 전체. 가리지 않은 값이라 저장하거나 로그에 남기지 않는다
 */
public record MemberContact(String name, String phoneNumber) {

	/** 이름과 휴대폰 번호가 로그에 남지 않게 가린다. */
	@Override
	public String toString() {
		return "MemberContact[name=***, phoneNumber=***]";
	}

}
