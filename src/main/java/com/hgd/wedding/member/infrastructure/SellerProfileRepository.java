package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.domain.SellerProfile;
import com.hgd.wedding.member.domain.SellerProfileStatus;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 판매자 프로필(업체 회원가입 신청) 조회와 저장. */
public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

	/** 신청 상태만 조회한다. 신청한 적이 없으면 비어 있다. 사업자 정보와 연락처는 필요 없어 읽지 않는다. */
	@Query("select sellerProfile.status from SellerProfile sellerProfile where sellerProfile.member.id = :memberId")
	Optional<SellerProfileStatus> findStatusByMemberId(@Param("memberId") Long memberId);

}
