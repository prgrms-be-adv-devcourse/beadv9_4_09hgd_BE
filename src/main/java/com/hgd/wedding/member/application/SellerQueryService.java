package com.hgd.wedding.member.application;

import com.hgd.wedding.member.api.SellerBusinessInfo;
import com.hgd.wedding.member.api.SellerPort;
import com.hgd.wedding.member.api.SellerRefundPolicy;
import com.hgd.wedding.member.domain.SellerProfile;
import com.hgd.wedding.member.domain.SellerProfileStatus;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;
import com.hgd.wedding.member.infrastructure.SellerProfileRefundPolicyRepository;
import com.hgd.wedding.member.infrastructure.SellerProfileRepository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 다른 도메인에 공개한 판매자 조회를 구현한다. 모든 메서드가 승인된(APPROVED) 판매자만 돌려준다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SellerQueryService implements SellerPort {

	private final SellerProfileRepository sellerProfileRepository;
	private final SellerProfileRefundPolicyRepository sellerProfileRefundPolicyRepository;

	@Override
	public Map<Long, String> getBusinessNames(Collection<Long> sellerIds) {
		if (sellerIds.isEmpty()) {
			return Map.of();
		}
		return sellerProfileRepository.findAllByMemberIdInAndStatus(sellerIds, SellerProfileStatus.APPROVED).stream()
			.collect(Collectors.toMap(this::getSellerId, SellerProfile::getSellerName));
	}

	@Override
	public Map<Long, List<SellerRefundPolicy>> getRefundPolicies(Collection<Long> sellerIds) {
		if (sellerIds.isEmpty()) {
			return Map.of();
		}
		return sellerProfileRefundPolicyRepository
			.findAllByMemberIdInAndSellerStatus(sellerIds, SellerProfileStatus.APPROVED).stream()
			.collect(Collectors.groupingBy(
				policy -> getSellerId(policy.getSellerProfile()),
				Collectors.mapping(
					policy -> new SellerRefundPolicy(policy.getDaysBefore(), policy.getPenaltyRate()),
					Collectors.toList()
				)
			));
	}

	@Override
	public SellerBusinessInfo getBusinessInfo(Long sellerId) {
		return sellerProfileRepository.findWithMemberByMemberIdAndStatus(sellerId, SellerProfileStatus.APPROVED)
			.map(this::toBusinessInfo)
			.orElseThrow(() -> new MemberException(MemberErrorCode.SELLER_PROFILE_NOT_FOUND));
	}

	/** 판매자 번호는 seller_profile의 id가 아니라 회원 번호다. */
	private Long getSellerId(SellerProfile sellerProfile) {
		return sellerProfile.getMember().getId();
	}

	private SellerBusinessInfo toBusinessInfo(SellerProfile sellerProfile) {
		return new SellerBusinessInfo(
			getSellerId(sellerProfile),
			sellerProfile.getSellerName(),
			sellerProfile.getBusinessRegistrationNumber(),
			sellerProfile.getRepresentativeName(),
			sellerProfile.getMember().getEmail(),
			sellerProfile.getContactPhoneNumber()
		);
	}

}
