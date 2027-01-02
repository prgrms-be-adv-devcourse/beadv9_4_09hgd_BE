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
	/** 로그인 실패(F5). 이메일 없음, 비밀번호 틀림, 탈퇴 회원을 구분하지 않아 가입 여부가 드러나지 않게 한다. */
	AUTH_INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
	/** 로그인 5회 연속 실패로 10분 동안 잠김(A6). 잠긴 동안은 비밀번호가 맞아도 이 코드로 응답한다. */
	AUTH_LOGIN_TEMPORARILY_LOCKED(HttpStatus.TOO_MANY_REQUESTS, "로그인에 5회 실패해 10분 동안 잠겼습니다. 잠시 후 다시 시도해 주세요."),
	/** Refresh Token이 없거나 만료됐거나 이미 사용됨. 탈퇴 회원의 재발급도 이 코드로 응답한다. */
	AUTH_INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요."),
	/** 이용 정지된 회원. 로그인에서는 비밀번호가 맞을 때만 이 코드로 응답한다(F5). */
	MEMBER_SUSPENDED(HttpStatus.FORBIDDEN, "이용이 정지된 회원입니다."),
	/** 회원 번호에 해당하는 회원이 없음. 탈퇴한 회원은 행이 남아 있어 이 코드가 아니다. */
	MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다."),
	/** 정지되었거나 탈퇴한 회원. 주문, 공구 참여, 충전 직전의 상태 확인에서만 쓴다. */
	MEMBER_NOT_ACTIVE(HttpStatus.FORBIDDEN, "이용할 수 없는 회원입니다."),
	/** 판매자 정보가 없거나 승인되지 않음 */
	SELLER_PROFILE_NOT_FOUND(HttpStatus.NOT_FOUND, "판매자 정보를 찾을 수 없습니다."),
	/** 예상하지 못한 서버 오류(코드 이름은 팀에서 아직 정하지 않음). 자세한 원인은 응답에 넣지 않는다. */
	INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다.");

	/** 응답의 HTTP 상태 코드 */
	private final HttpStatus status;
	/** 사용자에게 보여 줄 메시지. 개인정보나 내부 원인은 적지 않는다. */
	private final String message;

}
