package com.hgd.wedding.member.presentation;

import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 다른 도메인이 MemberPort나 SellerPort를 부르다 난 회원 예외를 팀 공통 실패 응답으로 바꾼다.
 * 모든 도메인의 컨트롤러에 적용되므로 MemberException 말고 다른 예외는 여기에 추가하지 않는다.
 * 다른 도메인이 이 예외를 원인(cause)으로 넣어 자기 예외로 감싸도, 그 예외가 아니라 회원 에러 코드로 응답한다.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MemberPortExceptionHandler {

	@ExceptionHandler(MemberException.class)
	public ResponseEntity<MemberApiResponse<Void>> handleMemberException(MemberException exception) {
		MemberErrorCode errorCode = exception.getErrorCode();
		return ResponseEntity
			.status(errorCode.getStatus())
			.body(MemberApiResponse.fail(MemberErrorResponse.of(errorCode)));
	}

}
