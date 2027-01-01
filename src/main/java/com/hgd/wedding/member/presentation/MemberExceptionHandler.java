package com.hgd.wedding.member.presentation;

import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;

import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** 회원 컨트롤러에서 난 예외를 팀 공통 실패 응답으로 바꾼다. 다른 도메인에는 적용하지 않는다. */
@Slf4j
@RestControllerAdvice(basePackages = "com.hgd.wedding.member")
public class MemberExceptionHandler {

	/** 값을 필요한 타입으로 바꾸지 못했을 때의 사유 */
	private static final String TYPE_MISMATCH_REASON = "형식이 올바르지 않습니다.";
	/** 로그에 남길 예외 원인의 최대 단계. 원인이 서로를 가리켜도 끝나게 한다. */
	private static final int MAX_CAUSE_DEPTH = 5;
	/** 로그에 남길 예외 하나당 코드 위치의 최대 줄 수 */
	private static final int MAX_STACK_LINES = 20;

	@ExceptionHandler(MemberException.class)
	public ResponseEntity<MemberApiResponse<Void>> handleMemberException(MemberException exception) {
		return toResponse(exception.getErrorCode(), List.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<MemberApiResponse<Void>> handleInvalidBody(MethodArgumentNotValidException exception) {
		return toResponse(MemberErrorCode.INVALID_INPUT, toDetails(exception.getFieldErrors()));
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<MemberApiResponse<Void>> handleInvalidParameter(HandlerMethodValidationException exception) {
		List<MemberFieldError> details = new ArrayList<>();
		for (ParameterValidationResult result : exception.getParameterValidationResults()) {
			if (result instanceof ParameterErrors errors) {
				details.addAll(toDetails(errors.getFieldErrors()));
				continue;
			}
			String parameterName = result.getMethodParameter().getParameterName();
			for (MessageSourceResolvable error : result.getResolvableErrors()) {
				details.add(new MemberFieldError(parameterName, error.getDefaultMessage()));
			}
		}
		return toResponse(MemberErrorCode.INVALID_INPUT, details);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<MemberApiResponse<Void>> handleMissingParameter(
		MissingServletRequestParameterException exception
	) {
		return toResponse(
			MemberErrorCode.INVALID_INPUT,
			List.of(new MemberFieldError(exception.getParameterName(), "필수 값입니다."))
		);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<MemberApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
		return toResponse(
			MemberErrorCode.INVALID_INPUT,
			List.of(new MemberFieldError(exception.getName(), TYPE_MISMATCH_REASON))
		);
	}

	/** JSON을 읽지 못하면 어느 필드인지 확실하지 않아 details를 넣지 않는다. */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<MemberApiResponse<Void>> handleUnreadableBody() {
		return toResponse(MemberErrorCode.INVALID_INPUT, List.of());
	}

	/** 예상하지 못한 오류. Spring이 응답을 정하는 예외는 500으로 바꾸지 않고 다시 던진다. */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<MemberApiResponse<Void>> handleUnexpected(Exception exception) throws Exception {
		if (isHandledBySpring(exception)) {
			throw exception;
		}
		log.error("회원 API에서 예상하지 못한 오류가 발생했습니다.{}", describeWithoutMessage(exception));
		return toResponse(MemberErrorCode.INTERNAL_SERVER_ERROR, List.of());
	}

	/** 415처럼 상태가 정해진 예외와, 보안 필터가 401이나 403으로 바꿔 줄 Spring Security 예외인지 확인한다. */
	private boolean isHandledBySpring(Exception exception) {
		return exception instanceof ErrorResponse
			|| exception instanceof AuthenticationException
			|| exception instanceof AccessDeniedException;
	}

	private ResponseEntity<MemberApiResponse<Void>> toResponse(
		MemberErrorCode errorCode,
		List<MemberFieldError> details
	) {
		return ResponseEntity
			.status(errorCode.getStatus())
			.body(MemberApiResponse.fail(MemberErrorResponse.of(errorCode, details)));
	}

	/** Spring의 FieldError에는 사용자가 입력한 값이 들어 있어 필드 이름과 사유만 옮긴다. */
	private List<MemberFieldError> toDetails(List<FieldError> fieldErrors) {
		return fieldErrors.stream()
			.map(this::toDetail)
			.toList();
	}

	/** 타입 변환에 실패했을 때의 Spring 기본 문구에는 자바 클래스 이름과 입력한 값이 들어 있어 쓰지 않는다. */
	private MemberFieldError toDetail(FieldError error) {
		String reason = error.isBindingFailure() ? TYPE_MISMATCH_REASON : error.getDefaultMessage();
		return new MemberFieldError(error.getField(), reason);
	}

	/** 예외 메시지에는 이메일 같은 개인정보나 토큰이 섞일 수 있어, 예외 종류와 코드 위치만 남긴다. */
	private String describeWithoutMessage(Throwable exception) {
		StringBuilder description = new StringBuilder();
		Throwable current = exception;
		for (int depth = 0; current != null && depth < MAX_CAUSE_DEPTH; depth++) {
			description.append("\n").append(current.getClass().getName());
			StackTraceElement[] stackTrace = current.getStackTrace();
			for (int line = 0; line < Math.min(stackTrace.length, MAX_STACK_LINES); line++) {
				description.append("\n\tat ").append(stackTrace[line]);
			}
			current = current.getCause();
		}
		return description.toString();
	}

}
