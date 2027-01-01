package com.hgd.wedding.product.api;

import java.util.Collection;
import java.util.List;

/**
 * 상품이 공구에 대해 알아야 하는 것. 상품이 선언하고 공구가 구현한다.
 * 의존 방향을 공구 → 상품 하나로 유지하려고, 상품은 groupbuy 패키지를 직접 부르지 않는다.
 */
public interface ProductGroupbuyPort {

	/** 끝나지 않은 공구(오픈 전, 모집 중, 마감 처리 중)가 있는지. product 삭제를 막을 때 쓴다. product_normal 판매 중단은 공구에 영향을 주지 않아 막지 않는다. */
	boolean existsActiveGroupbuy(Long productId);

	/** 받은 상품 중 모집 중인 공구가 있는 상품 ID. 목록의 공구 진행 표시에 쓴다. */
	List<Long> getRecruitingProductIds(Collection<Long> productIds);

	/** 모집 중인 공구가 있는 모든 상품 ID. 목록의 공구 진행 중 필터에 쓴다. */
	List<Long> getAllRecruitingProductIds();

}
