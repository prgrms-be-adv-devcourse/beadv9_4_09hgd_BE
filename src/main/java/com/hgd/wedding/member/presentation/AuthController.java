package com.hgd.wedding.member.presentation;

import com.hgd.wedding.member.api.LoginMember;
import com.hgd.wedding.member.application.EmailLoginService;
import com.hgd.wedding.member.application.IssuedTokens;
import com.hgd.wedding.member.application.LoginResult;
import com.hgd.wedding.member.application.LogoutService;
import com.hgd.wedding.member.application.TokenReissueService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 로그인과 토큰 API. */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final EmailLoginService emailLoginService;
	private final TokenReissueService tokenReissueService;
	private final LogoutService logoutService;

	@PostMapping("/login")
	public MemberApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		LoginResult result = emailLoginService.login(request.email(), request.password());
		return MemberApiResponse.ok(LoginResponse.from(result));
	}

	/** Access Token이 만료됐을 때 부르므로 로그인 없이 쓸 수 있고, Refresh Token만으로 회원을 찾는다. */
	@PostMapping("/token/reissue")
	public MemberApiResponse<ReissueResponse> reissue(@RequestBody RefreshTokenRequest request) {
		IssuedTokens tokens = tokenReissueService.reissue(request.refreshToken());
		return MemberApiResponse.ok(ReissueResponse.from(tokens));
	}

	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void logout(
		@AuthenticationPrincipal LoginMember loginMember,
		@RequestBody RefreshTokenRequest request
	) {
		logoutService.logout(loginMember.memberId(), request.refreshToken());
	}

}
