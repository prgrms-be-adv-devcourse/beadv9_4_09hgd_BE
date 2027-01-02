package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.domain.SellerProfileRefundPolicy;
import com.hgd.wedding.member.domain.SellerProfileStatus;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 업체의 위약금 규정 구간 조회와 저장. */
public interface SellerProfileRefundPolicyRepository extends JpaRepository<SellerProfileRefundPolicy, Long> {

	/** 여러 회원의 위약금 구간 중 판매자 상태가 맞는 것을 한 번에, daysBefore가 긴 것부터 찾는다. */
	@Query("""
		select policy from SellerProfileRefundPolicy policy
		join fetch policy.sellerProfile sellerProfile
		where sellerProfile.member.id in :memberIds and sellerProfile.status = :status
		order by policy.daysBefore desc
		""")
	List<SellerProfileRefundPolicy> findAllByMemberIdInAndSellerStatus(
		@Param("memberIds") Collection<Long> memberIds,
		@Param("status") SellerProfileStatus status
	);

}
