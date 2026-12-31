package com.hgd.wedding.groupbuy.application;

import com.hgd.wedding.groupbuy.domain.GroupbuyStatus;
import com.hgd.wedding.groupbuy.infrastructure.GroupbuyRepository;
import com.hgd.wedding.product.api.ProductGroupbuyPort;

import java.util.Collection;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 상품이 선언한 공구 조회를 구현한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductGroupbuyService implements ProductGroupbuyPort {

	private final GroupbuyRepository groupbuyRepository;

	@Override
	public boolean existsActiveGroupbuy(Long productId) {
		return groupbuyRepository.existsByProductIdAndStatusIn(productId, GroupbuyStatus.ACTIVE);
	}

	@Override
	public List<Long> getRecruitingProductIds(Collection<Long> productIds) {
		return groupbuyRepository.findProductIdsByStatusAndProductIdIn(GroupbuyStatus.RECRUITING, productIds);
	}

	@Override
	public List<Long> getAllRecruitingProductIds() {
		return groupbuyRepository.findProductIdsByStatus(GroupbuyStatus.RECRUITING);
	}

}
