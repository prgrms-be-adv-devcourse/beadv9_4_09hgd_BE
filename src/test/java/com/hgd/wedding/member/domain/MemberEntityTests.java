package com.hgd.wedding.member.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hgd.wedding.TestcontainersConfiguration;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** 회원 엔티티의 유니크 제약과 기본값이 DB에서 실제로 동작하는지 확인한다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class MemberEntityTests {

	private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 1, 10, 0);

	@Autowired
	private EntityManager em;

	@Test
	void 같은_닉네임은_한_명만_쓸_수_있다() {
		saveMember(1, "핑구");

		assertThatThrownBy(() -> saveMember(2, "핑구"))
			.isInstanceOfSatisfying(ConstraintViolationException.class, exception ->
				assertThat(exception.getConstraintName()).isEqualTo("uk_member_nickname"));
	}

	@Test
	void 닉네임이_없는_회원은_여러_명_저장할_수_있다() {
		Member first = saveMember(1, null);
		Member second = saveMember(2, null);

		assertThat(first.getId()).isNotNull();
		assertThat(second.getId()).isNotNull().isNotEqualTo(first.getId());
	}

	@Test
	void 한_업체에_같은_날짜의_위약금_구간은_하나만_저장된다() {
		SellerProfile sellerProfile = saveSellerProfile(1);
		saveRefundPolicy(sellerProfile, 10, "50");

		assertThatThrownBy(() -> saveRefundPolicy(sellerProfile, 10, "30"))
			.isInstanceOfSatisfying(ConstraintViolationException.class, exception ->
				assertThat(exception.getConstraintName())
					.isEqualTo("uk_seller_profile_refund_policy_seller_profile_id_days_before"));
	}

	@Test
	void 업체가_다르면_같은_날짜의_위약금_구간을_저장할_수_있다() {
		SellerProfileRefundPolicy first = saveRefundPolicy(saveSellerProfile(1), 10, "50");
		SellerProfileRefundPolicy second = saveRefundPolicy(saveSellerProfile(2), 10, "50");

		assertThat(first.getId()).isNotNull();
		assertThat(second.getId()).isNotNull().isNotEqualTo(first.getId());
	}

	@Test
	void 빌더로_만든_휴대폰_인증의_입력_횟수는_0이다() {
		MemberPhoneVerification verification = MemberPhoneVerification.builder()
			.phoneNumberHash("phone-hash")
			.codeHash("code-hash")
			.expiresAt(NOW.plusMinutes(5))
			.build();
		assertThat(verification.getAttemptCount()).isZero();

		em.persist(verification);
		em.flush();
		em.clear();

		assertThat(em.find(MemberPhoneVerification.class, verification.getId()).getAttemptCount()).isZero();
	}

	/** JPA로 저장하면 항상 값을 넣으므로, DB 기본값은 컬럼을 뺀 SQL로 확인한다. */
	@Test
	void 입력_횟수를_빼고_SQL로_저장하면_DB_기본값_0이_들어간다() {
		em.createNativeQuery("""
				insert into member.member_phone_verification
					(phone_number_hash, code_hash, expires_at, created_at, updated_at)
				values ('phone-hash', 'code-hash', :now, :now, :now)
				""")
			.setParameter("now", NOW)
			.executeUpdate();

		Object attemptCount = em.createNativeQuery(
			"select attempt_count from member.member_phone_verification where phone_number_hash = 'phone-hash'"
		).getSingleResult();
		assertThat(attemptCount).isEqualTo(0);
	}

	private Member saveMember(int number, String nickname) {
		Member member = Member.builder()
			.email("member" + number + "@example.com")
			.name("회원" + number)
			.nickname(nickname)
			.phoneNumberHash("phone-hash-" + number)
			.build();
		em.persist(member);
		em.flush();
		return member;
	}

	private SellerProfile saveSellerProfile(int number) {
		SellerProfile sellerProfile = SellerProfile.builder()
			.member(saveMember(number, "닉네임" + number))
			.sellerName("업체" + number)
			.representativeName("대표" + number)
			.businessRegistrationNumber("000000000" + number)
			.businessCategory(SellerProfileBusinessCategory.STUDIO)
			.contactPhoneNumber("contact-" + number)
			.address("주소" + number)
			.appliedAt(NOW)
			.build();
		em.persist(sellerProfile);
		em.flush();
		return sellerProfile;
	}

	private SellerProfileRefundPolicy saveRefundPolicy(SellerProfile sellerProfile, int daysBefore, String penaltyRate) {
		SellerProfileRefundPolicy refundPolicy = SellerProfileRefundPolicy.builder()
			.sellerProfile(sellerProfile)
			.daysBefore(daysBefore)
			.penaltyRate(new BigDecimal(penaltyRate))
			.build();
		em.persist(refundPolicy);
		em.flush();
		return refundPolicy;
	}

}
