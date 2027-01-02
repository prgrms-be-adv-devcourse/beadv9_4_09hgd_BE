package com.hgd.wedding.member.api;

/**
 * 정산이 판매자를 PG사에 등록할 때 쓰는 사업자 정보(F7). 정산만 쓴다. 정산 계좌는 회원이 갖고 있지 않아 들어 있지 않다.
 *
 * @param sellerId 판매자 번호. 회원 번호와 같은 값
 * @param sellerName 업체명
 * @param businessRegistrationNumber 사업자등록번호 전체. PG 등록에 필요해 가리지 않는다
 * @param representativeName 대표자명
 * @param email 가입한 이메일
 * @param contactPhoneNumber 업체 연락처
 */
public record SellerBusinessInfo(
	Long sellerId,
	String sellerName,
	String businessRegistrationNumber,
	String representativeName,
	String email,
	String contactPhoneNumber
) {

	/** 사업자등록번호, 대표자명, 이메일, 연락처가 로그에 남지 않게 뺀다. */
	@Override
	public String toString() {
		return "SellerBusinessInfo[sellerId=" + sellerId + ", sellerName=" + sellerName + "]";
	}

}
