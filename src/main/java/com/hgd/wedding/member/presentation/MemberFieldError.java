package com.hgd.wedding.member.presentation;

/**
 * 입력값 오류 한 건. 비밀번호 등이 응답에 섞이지 않게 입력한 값은 담지 않는다.
 *
 * @param field 오류가 난 요청 필드 이름
 * @param reason 사용자에게 보여 줄 사유
 */
public record MemberFieldError(String field, String reason) {
}
