package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.domain.SellerProfile;
import com.hgd.wedding.member.domain.SellerProfileStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 판매자 프로필(업체 회원가입 신청) 조회와 저장. */
public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

	/** 신청 상태만 조회한다. 신청한 적이 없으면 비어 있다. 사업자 정보와 연락처는 필요 없어 읽지 않는다. */
	@Query("select sellerProfile.status from SellerProfile sellerProfile where sellerProfile.member.id = :memberId")
	Optional<SellerProfileStatus> findStatusByMemberId(@Param("memberId") Long memberId);

	/** 여러 회원의 판매자 프로필 중 상태가 맞는 것만 한 번에 찾는다. 회원 정보는 함께 읽지 않으므로 회원 번호만 꺼내 쓴다. */
	List<SellerProfile> findAllByMemberIdInAndStatus(Collection<Long> memberIds, SellerProfileStatus status);

	/** 상태가 맞는 판매자 프로필을 회원 정보와 함께 읽는다. 가입 이메일이 필요할 때 쓴다. */
	@EntityGraph(attributePaths = "member")
	Optional<SellerProfile> findWithMemberByMemberIdAndStatus(Long memberId, SellerProfileStatus status);

}
