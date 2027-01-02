package com.hgd.wedding.member.application;

import com.hgd.wedding.member.api.LoginMemberRole;
import com.hgd.wedding.member.api.MemberContact;
import com.hgd.wedding.member.api.MemberPort;
import com.hgd.wedding.member.api.MemberSummary;
import com.hgd.wedding.member.api.MemberSummaryStatus;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberStatus;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;
import com.hgd.wedding.member.infrastructure.MemberRepository;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 다른 도메인에 공개한 회원 조회를 구현한다. 엔티티는 밖으로 내보내지 않고 필요한 값만 옮겨 담는다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberQueryService implements MemberPort {

	private final MemberRepository memberRepository;

	@Override
	public MemberSummary getMember(Long memberId) {
		return memberRepository.findById(memberId)
			.map(this::toSummary)
			.orElseThrow(() -> new MemberException(MemberErrorCode.MEMBER_NOT_FOUND));
	}

	@Override
	public Map<Long, MemberSummary> getMembers(Collection<Long> memberIds) {
		if (memberIds.isEmpty()) {
			return Map.of();
		}
		return memberRepository.findAllById(memberIds).stream()
			.collect(Collectors.toMap(Member::getId, this::toSummary));
	}

	@Override
	public void validateActive(Long memberId) {
		MemberStatus status = memberRepository.findStatusById(memberId)
			.orElseThrow(() -> new MemberException(MemberErrorCode.MEMBER_NOT_FOUND));
		if (status != MemberStatus.ACTIVE) {
			throw new MemberException(MemberErrorCode.MEMBER_NOT_ACTIVE);
		}
	}

	@Override
	public Map<Long, String> getNicknames(Collection<Long> memberIds) {
		if (memberIds.isEmpty()) {
			return Map.of();
		}
		return memberRepository.findAllById(memberIds).stream()
			.filter(this::hasVisibleNickname)
			.collect(Collectors.toMap(Member::getId, Member::getNickname));
	}

	@Override
	public Map<Long, MemberContact> getContacts(Collection<Long> memberIds) {
		if (memberIds.isEmpty()) {
			return Map.of();
		}
		return memberRepository.findAllContactableByIdIn(memberIds).stream()
			.collect(Collectors.toMap(
				Member::getId,
				member -> new MemberContact(member.getName(), member.getPhoneNumber())
			));
	}

	/** 닉네임 컬럼은 null을 허용하므로 상태와 따로 확인한다. Collectors.toMap은 값이 null이면 NullPointerException을 던진다. */
	private boolean hasVisibleNickname(Member member) {
		return member.getStatus() != MemberStatus.WITHDRAWN && member.getNickname() != null;
	}

	/** 공개용 enum은 회원 도메인의 enum과 이름이 같아 이름으로 바꾼다. */
	private MemberSummary toSummary(Member member) {
		return new MemberSummary(
			member.getId(),
			member.getName(),
			LoginMemberRole.valueOf(member.getRole().name()),
			MemberSummaryStatus.valueOf(member.getStatus().name())
		);
	}

}
