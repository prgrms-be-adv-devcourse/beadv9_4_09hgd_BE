package com.hgd.wedding.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.member.api.SellerBusinessInfo;
import com.hgd.wedding.member.api.SellerPort;
import com.hgd.wedding.member.api.SellerRefundPolicy;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.member.domain.SellerProfile;
import com.hgd.wedding.member.domain.SellerProfileBusinessCategory;
import com.hgd.wedding.member.domain.SellerProfileRefundPolicy;
import com.hgd.wedding.member.domain.SellerProfileStatus;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** 다른 도메인에 공개한 판매자 조회가 승인된 판매자만 돌려주는지, 여러 명을 물어도 쿼리가 늘지 않는지 확인한다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class SellerQueryServiceTests {

	private static final Long UNKNOWN_SELLER_ID = -1L;

	@Autowired
	private SellerPort sellerPort;

	@Autowired
	private EntityManager em;

	@Test
	void 업체명은_회원_번호를_키로_준다() {
		saveMember("buyer", MemberRole.MEMBER);
		SellerProfile seller = saveSeller("1", SellerProfileStatus.APPROVED);
		Long memberId = seller.getMember().getId();
		assertThat(memberId).isNotEqualTo(seller.getId());

		assertThat(sellerPort.getBusinessNames(List.of(memberId)))
			.containsOnly(Map.entry(memberId, "업체1"));
	}

	@Test
	void 업체명과_위약금_규정은_없거나_승인되지_않은_판매자가_빠진다() {
		SellerProfile approved = saveSeller("1", SellerProfileStatus.APPROVED);
		SellerProfile pending = saveSeller("2", SellerProfileStatus.PENDING);
		SellerProfile rejected = saveSeller("3", SellerProfileStatus.REJECTED);
		for (SellerProfile seller : List.of(approved, pending, rejected)) {
			savePolicy(seller, 10, 50);
		}
		List<Long> sellerIds = List.of(
			approved.getMember().getId(),
			pending.getMember().getId(),
			rejected.getMember().getId(),
			UNKNOWN_SELLER_ID
		);

		assertThat(sellerPort.getBusinessNames(sellerIds)).containsOnlyKeys(approved.getMember().getId());
		assertThat(sellerPort.getRefundPolicies(sellerIds)).containsOnlyKeys(approved.getMember().getId());
	}

	@Test
	void 위약금_구간은_판매자별로_나뉘고_긴_구간부터_나온다() {
		SellerProfile first = saveSeller("1", SellerProfileStatus.APPROVED);
		SellerProfile second = saveSeller("2", SellerProfileStatus.APPROVED);
		savePolicy(first, 10, 50);
		savePolicy(second, 20, 30);
		savePolicy(first, 30, 0);
		savePolicy(first, 3, 80);

		Map<Long, List<SellerRefundPolicy>> policies = sellerPort.getRefundPolicies(
			List.of(first.getMember().getId(), second.getMember().getId()));

		assertThat(policies).containsOnly(
			Map.entry(first.getMember().getId(), List.of(
				new SellerRefundPolicy(30, new BigDecimal("0.00")),
				new SellerRefundPolicy(10, new BigDecimal("50.00")),
				new SellerRefundPolicy(3, new BigDecimal("80.00"))
			)),
			Map.entry(second.getMember().getId(), List.of(new SellerRefundPolicy(20, new BigDecimal("30.00"))))
		);
	}

	@Test
	void 정산용_사업자_정보를_가입_이메일과_함께_준다() {
		Long sellerId = saveSeller("1", SellerProfileStatus.APPROVED).getMember().getId();

		assertThat(sellerPort.getBusinessInfo(sellerId)).isEqualTo(new SellerBusinessInfo(
			sellerId, "업체1", "0000000001", "대표1", "seller1@example.com", "연락처1"));
	}

	@ParameterizedTest
	@EnumSource(value = SellerProfileStatus.class, names = {"PENDING", "REJECTED"})
	void 승인되지_않은_판매자의_사업자_정보는_404다(SellerProfileStatus status) {
		Long sellerId = saveSeller("1", status).getMember().getId();

		assertThat(findErrorCode(() -> sellerPort.getBusinessInfo(sellerId)))
			.isEqualTo(MemberErrorCode.SELLER_PROFILE_NOT_FOUND);
	}

	@Test
	void 신청한_적이_없는_회원의_사업자_정보는_404다() {
		Member member = saveMember("buyer", MemberRole.MEMBER);

		assertThat(findErrorCode(() -> sellerPort.getBusinessInfo(member.getId())))
			.isEqualTo(MemberErrorCode.SELLER_PROFILE_NOT_FOUND);
	}

	@Test
	void 빈_목록이면_쿼리_없이_빈_결과를_준다() {
		long queryCount = countQueries(() -> {
			assertThat(sellerPort.getBusinessNames(List.of())).isEmpty();
			assertThat(sellerPort.getRefundPolicies(List.of())).isEmpty();
		});

		assertThat(queryCount).isZero();
	}

	@Test
	void 같은_번호가_두_번_와도_결과는_한_번만_나온다() {
		SellerProfile seller = saveSeller("1", SellerProfileStatus.APPROVED);
		savePolicy(seller, 10, 50);
		Long sellerId = seller.getMember().getId();
		List<Long> duplicatedIds = List.of(sellerId, sellerId);

		assertThat(sellerPort.getBusinessNames(duplicatedIds)).containsOnlyKeys(sellerId);
		assertThat(sellerPort.getRefundPolicies(duplicatedIds).get(sellerId)).hasSize(1);
	}

	@Test
	void 여러_명을_물어도_메서드마다_쿼리는_한_번이다() {
		SellerProfile first = saveSeller("1", SellerProfileStatus.APPROVED);
		SellerProfile second = saveSeller("2", SellerProfileStatus.APPROVED);
		SellerProfile third = saveSeller("3", SellerProfileStatus.APPROVED);
		for (SellerProfile seller : List.of(first, second, third)) {
			savePolicy(seller, 30, 0);
			savePolicy(seller, 10, 50);
		}
		List<Long> sellerIds = List.of(
			first.getMember().getId(), second.getMember().getId(), third.getMember().getId());

		assertThat(countQueries(() -> assertThat(sellerPort.getBusinessNames(sellerIds)).hasSize(3))).isOne();
		assertThat(countQueries(() -> assertThat(sellerPort.getRefundPolicies(sellerIds)).hasSize(3))).isOne();
		assertThat(countQueries(() -> sellerPort.getBusinessInfo(sellerIds.getFirst()))).isOne();
	}

	@Test
	void 로그에_찍어도_사업자_정보의_개인정보가_나오지_않는다() {
		SellerBusinessInfo info = new SellerBusinessInfo(
			1L, "업체", "1234567890", "대표이름", "seller@example.com", "0200000000");

		assertThat(info.toString())
			.doesNotContain("1234567890", "대표이름", "seller@example.com", "0200000000");
	}

	/** 예외가 나지 않으면 테스트가 실패한다. */
	private MemberErrorCode findErrorCode(Runnable call) {
		MemberException exception = catchThrowableOfType(MemberException.class, call::run);
		assertThat(exception).isNotNull();
		return exception.getErrorCode();
	}

	/** 실행하는 동안 DB로 보낸 SQL의 수를 센다. */
	private long countQueries(Runnable call) {
		em.clear();
		Statistics statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
		statistics.setStatisticsEnabled(true);
		try {
			statistics.clear();
			call.run();
			return statistics.getPrepareStatementCount();
		} finally {
			statistics.setStatisticsEnabled(false);
		}
	}

	private Member saveMember(String key, MemberRole role) {
		Member member = Member.builder()
			.email(key + "@example.com")
			.name("이름" + key)
			.nickname("닉" + key)
			.role(role)
			.build();
		persist(member);
		return member;
	}

	private SellerProfile saveSeller(String number, SellerProfileStatus status) {
		Member member = saveMember("seller" + number, MemberRole.SELLER);
		SellerProfile sellerProfile = SellerProfile.builder()
			.member(em.getReference(Member.class, member.getId()))
			.sellerName("업체" + number)
			.representativeName("대표" + number)
			.businessRegistrationNumber("000000000" + number)
			.businessCategory(SellerProfileBusinessCategory.STUDIO)
			.contactPhoneNumber("연락처" + number)
			.address("테스트 주소")
			.status(status)
			.appliedAt(LocalDateTime.of(2027, 1, 1, 10, 0))
			.build();
		persist(sellerProfile);
		return sellerProfile;
	}

	private void savePolicy(SellerProfile sellerProfile, int daysBefore, int penaltyRate) {
		persist(SellerProfileRefundPolicy.builder()
			.sellerProfile(em.getReference(SellerProfile.class, sellerProfile.getId()))
			.daysBefore(daysBefore)
			.penaltyRate(BigDecimal.valueOf(penaltyRate))
			.build());
	}

	/** DB에 바로 저장하고 JPA의 기억을 비워, 조회할 때 DB에서 새로 읽게 한다. */
	private void persist(Object entity) {
		em.persist(entity);
		em.flush();
		em.clear();
	}

}
