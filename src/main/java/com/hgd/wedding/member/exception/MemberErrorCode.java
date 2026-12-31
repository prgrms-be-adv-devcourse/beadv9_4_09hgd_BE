package com.hgd.wedding.member.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

/** 회원 도메인의 에러 코드. enum 이름이 응답의 code로 나간다. */
@Getter
@RequiredArgsConstructor
public enum MemberErrorCode {

	/** 입력값 오류 */
	INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
	/** 토큰 없음·만료 */
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
	/** 권한 없음 */
	FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
	/** 예상하지 못한 서버 오류(코드 이름은 팀에서 아직 정하지 않음). 자세한 원인은 응답에 넣지 않는다. */
	INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다.");

	/** 응답의 HTTP 상태 코드 */
	private final HttpStatus status;
	/** 사용자에게 보여 줄 메시지. 개인정보나 내부 원인은 적지 않는다. */
	private final String message;

}
