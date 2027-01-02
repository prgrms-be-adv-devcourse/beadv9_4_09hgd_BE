package com.hgd.wedding.member.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 다른 도메인이 판매자(업체) 정보를 조회하는 창구(F6). sellerId는 회원 번호와 같은 값이고, 승인된 판매자만 돌려준다.
 * 여러 판매자를 묻는 메서드는 줄 수 없는 판매자를 결과에서 뺄 뿐 예외를 던지지 않으므로, 부르는 쪽은 값이 없는 경우를 처리해야 한다.
 */
public interface SellerPort {

	/** 업체명을 판매자 번호별로 한 번에 조회한다. 지금 이름이므로, 주문 당시 이름이 필요하면 부르는 쪽이 저장해 둔다(D6). */
	Map<Long, String> getBusinessNames(Collection<Long> sellerIds);

	/**
	 * 위약금 규정을 판매자 번호별로 한 번에 조회한다. 구간은 daysBefore가 긴 것부터 들어 있다.
	 * 결과에 없는 판매자를 위약금 0%나 100%로 여기면 안 된다. 승인된 판매자는 구간이 1개 이상이라, 없으면 데이터가 잘못된 것이다.
	 */
	Map<Long, List<SellerRefundPolicy>> getRefundPolicies(Collection<Long> sellerIds);

	/**
	 * 정산의 판매자 PG 등록에 쓸 사업자 정보(F7). 개인정보가 들어 있어 정산이 아닌 도메인은 쓰지 않는다.
	 * 판매자 정보가 없거나 승인되지 않았으면 404 SELLER_PROFILE_NOT_FOUND 예외를 던진다.
	 * 같은 트랜잭션에서 부르면 이 예외를 잡아도 트랜잭션 전체가 롤백된다.
	 */
	SellerBusinessInfo getBusinessInfo(Long sellerId);

}
