package com.hgd.wedding.member.infrastructure.security;

import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.presentation.MemberApiResponse;
import com.hgd.wedding.member.presentation.MemberErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

/**
 * 보안 필터에서 막힌 요청에 401과 403을 공통 실패 형식으로 응답한다. 컨트롤러에 닿기 전이라 MemberExceptionHandler가 처리할 수 없다.
 * 만료인지 위조인지 같은 자세한 이유는 응답에 넣지 않는다.
 */
@Component
@RequiredArgsConstructor
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

	private final JsonMapper jsonMapper;

	/** 로그인하지 않았거나 토큰이 만료·위조됐을 때 */
	@Override
	public void commence(
		HttpServletRequest request,
		HttpServletResponse response,
		AuthenticationException exception
	) throws IOException {
		writeError(response, MemberErrorCode.UNAUTHORIZED);
	}

	/** 로그인했지만 역할이 맞지 않을 때 */
	@Override
	public void handle(
		HttpServletRequest request,
		HttpServletResponse response,
		AccessDeniedException exception
	) throws IOException {
		writeError(response, MemberErrorCode.FORBIDDEN);
	}

	private void writeError(HttpServletResponse response, MemberErrorCode errorCode) throws IOException {
		response.setStatus(errorCode.getStatus().value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		MemberApiResponse<Void> body = MemberApiResponse.fail(MemberErrorResponse.of(errorCode));
		jsonMapper.writeValue(response.getWriter(), body);
	}

}
