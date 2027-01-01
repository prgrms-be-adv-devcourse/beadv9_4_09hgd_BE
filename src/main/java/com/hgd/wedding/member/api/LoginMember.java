package com.hgd.wedding.member.api;

/**
 * 지금 요청을 보낸 로그인한 회원. 컨트롤러에서 {@code @AuthenticationPrincipal LoginMember}로 받는다.
 * 토큰에 담긴 값이라, 역할이나 정지 여부가 바뀌어도 토큰이 만료되거나 재발급되기 전까지는 반영되지 않는다.
 *
 * @param memberId 회원 번호. 다른 도메인의 member_id, seller_id와 같은 값
 * @param role 토큰을 발급할 때의 역할
 */
public record LoginMember(Long memberId, LoginMemberRole role) {
}
