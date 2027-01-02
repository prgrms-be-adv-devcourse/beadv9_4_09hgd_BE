package com.hgd.wedding.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.member.api.LoginMemberRole;
import com.hgd.wedding.member.api.MemberContact;
import com.hgd.wedding.member.api.MemberPort;
import com.hgd.wedding.member.api.MemberSummary;
import com.hgd.wedding.member.api.MemberSummaryStatus;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.member.domain.MemberStatus;
import com.hgd.wedding.member.domain.MemberTermsAgreement;
import com.hgd.wedding.member.domain.MemberTermsType;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;

import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.Arrays;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** 다른 도메인에 공개한 회원 조회가 줄 수 없는 회원을 빼는지, 여러 명을 물어도 쿼리가 늘지 않는지 확인한다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class MemberQueryServiceTests {

	private static final Long UNKNOWN_MEMBER_ID = -1L;
	private static final LocalDateTime AGREED_AT = LocalDateTime.of(2027, 1, 1, 10, 0);

	@Autowired
	private MemberPort memberPort;

	@Autowired
	private EntityManager em;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void 회원_한_명의_번호와_이름과_역할과_상태를_준다() {
		Member seller = saveMember("seller", MemberRole.SELLER, MemberStatus.ACTIVE);

		assertThat(memberPort.getMember(seller.getId())).isEqualTo(
			new MemberSummary(seller.getId(), "이름seller", LoginMemberRole.SELLER, MemberSummaryStatus.ACTIVE));
	}

	@Test
	void 탈퇴한_회원도_상태와_함께_조회된다() {
		Member withdrawn = saveMember("withdrawn", MemberRole.MEMBER, MemberStatus.WITHDRAWN);

		assertThat(memberPort.getMember(withdrawn.getId()).status()).isEqualTo(MemberSummaryStatus.WITHDRAWN);
	}

	@Test
	void 없는_회원_한_명을_조회하면_404다() {
		assertThat(findErrorCode(() -> memberPort.getMember(UNKNOWN_MEMBER_ID)))
			.isEqualTo(MemberErrorCode.MEMBER_NOT_FOUND);
	}

	@Test
	void 여러_명을_조회하면_없는_회원만_빠진다() {
		Member active = saveMember("active", MemberRole.MEMBER, MemberStatus.ACTIVE);
		Member withdrawn = saveMember("withdrawn", MemberRole.MEMBER, MemberStatus.WITHDRAWN);

		assertThat(memberPort.getMembers(List.of(active.getId(), withdrawn.getId(), UNKNOWN_MEMBER_ID)))
			.containsOnlyKeys(active.getId(), withdrawn.getId());
	}

	@Test
	void 정상_회원은_상태_확인을_통과한다() {
		Member active = saveMember("active", MemberRole.MEMBER, MemberStatus.ACTIVE);

		assertThatCode(() -> memberPort.validateActive(active.getId())).doesNotThrowAnyException();
	}

	@ParameterizedTest
	@EnumSource(value = MemberStatus.class, names = {"SUSPENDED", "WITHDRAWN"})
	void 정지되거나_탈퇴한_회원은_상태_확인에서_403이다(MemberStatus status) {
		Member member = saveMember("inactive", MemberRole.MEMBER, status);

		assertThat(findErrorCode(() -> memberPort.validateActive(member.getId())))
			.isEqualTo(MemberErrorCode.MEMBER_NOT_ACTIVE);
	}

	@Test
	void 없는_회원은_상태_확인에서_404다() {
		assertThat(findErrorCode(() -> memberPort.validateActive(UNKNOWN_MEMBER_ID)))
			.isEqualTo(MemberErrorCode.MEMBER_NOT_FOUND);
	}

	@Test
	void 같은_트랜잭션에서_먼저_읽은_회원이라도_DB의_지금_상태로_확인한다() {
		Member member = saveMember("member", MemberRole.MEMBER, MemberStatus.ACTIVE);
		em.find(Member.class, member.getId());
		jdbcTemplate.update("update member.member set status = 'SUSPENDED' where id = ?", member.getId());

		assertThat(findErrorCode(() -> memberPort.validateActive(member.getId())))
			.isEqualTo(MemberErrorCode.MEMBER_NOT_ACTIVE);
	}

	@Test
	void 닉네임은_없거나_탈퇴한_회원만_빠지고_정지된_회원은_나온다() {
		Member active = saveMember("active", MemberRole.MEMBER, MemberStatus.ACTIVE);
		Member suspended = saveMember("suspended", MemberRole.MEMBER, MemberStatus.SUSPENDED);
		Member withdrawn = saveMember("withdrawn", MemberRole.MEMBER, MemberStatus.WITHDRAWN);

		Map<Long, String> nicknames = memberPort.getNicknames(
			List.of(active.getId(), suspended.getId(), withdrawn.getId(), UNKNOWN_MEMBER_ID));

		assertThat(nicknames).containsOnly(
			Map.entry(active.getId(), "닉active"),
			Map.entry(suspended.getId(), "닉suspended")
		);
	}

	@Test
	void 정상_회원이라도_닉네임이_null이면_오류_없이_빠진다() {
		Member named = saveMember("named", MemberRole.MEMBER, MemberStatus.ACTIVE);
		Member unnamed = Member.builder().email("unnamed@example.com").name("이름").build();
		persist(unnamed);

		assertThat(memberPort.getNicknames(List.of(named.getId(), unnamed.getId())))
			.containsOnlyKeys(named.getId());
	}

	@Test
	void 제3자_제공에_동의한_회원의_이름과_휴대폰_번호를_준다() {
		Member member = saveMember("member", MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(member, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);

		assertThat(memberPort.getContacts(List.of(member.getId())))
			.containsOnly(Map.entry(member.getId(), new MemberContact("이름member", "번호member")));
	}

	@Test
	void 연락처는_탈퇴했거나_동의한_적이_없는_회원이_빠지고_정지된_회원은_나온다() {
		Member suspended = saveMember("suspended", MemberRole.MEMBER, MemberStatus.SUSPENDED);
		Member withdrawn = saveMember("withdrawn", MemberRole.MEMBER, MemberStatus.WITHDRAWN);
		Member otherTermsOnly = saveMember("other", MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(suspended, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);
		saveAgreement(withdrawn, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);
		saveAgreement(otherTermsOnly, MemberTermsType.MARKETING, true, AGREED_AT);

		assertThat(memberPort.getContacts(
			List.of(suspended.getId(), withdrawn.getId(), otherTermsOnly.getId(), UNKNOWN_MEMBER_ID)))
			.containsOnlyKeys(suspended.getId());
	}

	@Test
	void 연락처는_agreedAt이_가장_늦은_동의_기록으로_판단한다() {
		Member revoked = saveMember("revoked", MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(revoked, MemberTermsType.THIRD_PARTY_PROVISION, false, AGREED_AT.plusDays(1));
		saveAgreement(revoked, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);
		Member agreedAgain = saveMember("again", MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(agreedAgain, MemberTermsType.THIRD_PARTY_PROVISION, false, AGREED_AT);
		saveAgreement(agreedAgain, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT.plusDays(1));

		assertThat(memberPort.getContacts(List.of(revoked.getId(), agreedAgain.getId())))
			.containsOnlyKeys(agreedAgain.getId());
	}

	@Test
	void 동의_시각이_같으면_나중에_저장한_기록으로_판단한다() {
		Member revoked = saveMember("revoked", MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(revoked, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);
		saveAgreement(revoked, MemberTermsType.THIRD_PARTY_PROVISION, false, AGREED_AT);
		Member agreedAgain = saveMember("again", MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(agreedAgain, MemberTermsType.THIRD_PARTY_PROVISION, false, AGREED_AT);
		saveAgreement(agreedAgain, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);

		assertThat(memberPort.getContacts(List.of(revoked.getId(), agreedAgain.getId())))
			.containsOnlyKeys(agreedAgain.getId());
	}

	@Test
	void 빈_목록이면_쿼리_없이_빈_결과를_준다() {
		long queryCount = countQueries(() -> {
			assertThat(memberPort.getMembers(List.of())).isEmpty();
			assertThat(memberPort.getNicknames(List.of())).isEmpty();
			assertThat(memberPort.getContacts(List.of())).isEmpty();
		});

		assertThat(queryCount).isZero();
	}

	@Test
	void 같은_번호가_두_번_와도_오류가_나지_않는다() {
		Member member = saveMember("member", MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(member, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);
		List<Long> duplicatedIds = List.of(member.getId(), member.getId());

		assertThat(memberPort.getMembers(duplicatedIds)).containsOnlyKeys(member.getId());
		assertThat(memberPort.getNicknames(duplicatedIds)).containsOnlyKeys(member.getId());
		assertThat(memberPort.getContacts(duplicatedIds)).containsOnlyKeys(member.getId());
	}

	@Test
	void 여러_명을_물어도_메서드마다_쿼리는_한_번이다() {
		List<Long> memberIds = List.of(
			saveContactableMember("a").getId(),
			saveContactableMember("b").getId(),
			saveContactableMember("c").getId()
		);

		assertThat(countQueries(() -> assertThat(memberPort.getMembers(memberIds)).hasSize(3))).isOne();
		assertThat(countQueries(() -> assertThat(memberPort.getNicknames(memberIds)).hasSize(3))).isOne();
		assertThat(countQueries(() -> assertThat(memberPort.getContacts(memberIds)).hasSize(3))).isOne();
	}

	/** 서비스가 이름으로 바꾸므로, 한쪽에만 값이 생기면 그 상태의 회원을 조회할 때 오류가 난다. */
	@Test
	void 공개용_상태의_이름이_회원_도메인의_상태와_같다() {
		assertThat(Arrays.stream(MemberSummaryStatus.values()).map(Enum::name))
			.containsExactlyInAnyOrderElementsOf(Arrays.stream(MemberStatus.values()).map(Enum::name).toList());
	}

	@Test
	void 로그에_찍어도_이름과_휴대폰_번호가_나오지_않는다() {
		MemberSummary summary = new MemberSummary(1L, "김이름", LoginMemberRole.MEMBER, MemberSummaryStatus.ACTIVE);
		MemberContact contact = new MemberContact("김이름", "01000000000");

		assertThat(summary.toString()).doesNotContain("김이름");
		assertThat(contact.toString()).doesNotContain("김이름", "01000000000");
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

	private Member saveContactableMember(String key) {
		Member member = saveMember(key, MemberRole.MEMBER, MemberStatus.ACTIVE);
		saveAgreement(member, MemberTermsType.THIRD_PARTY_PROVISION, true, AGREED_AT);
		return member;
	}

	private Member saveMember(String key, MemberRole role, MemberStatus status) {
		Member member = Member.builder()
			.email(key + "@example.com")
			.name("이름" + key)
			.nickname("닉" + key)
			.phoneNumber("번호" + key)
			.role(role)
			.status(status)
			.build();
		persist(member);
		return member;
	}

	private void saveAgreement(Member member, MemberTermsType type, boolean isAgreed, LocalDateTime agreedAt) {
		persist(MemberTermsAgreement.builder()
			.member(em.getReference(Member.class, member.getId()))
			.termsType(type)
			.termsVersion("2026-12-01")
			.isAgreed(isAgreed)
			.agreedAt(agreedAt)
			.build());
	}

	/** DB에 바로 저장하고 JPA의 기억을 비워, 조회할 때 DB에서 새로 읽게 한다. */
	private void persist(Object entity) {
		em.persist(entity);
		em.flush();
		em.clear();
	}

}
