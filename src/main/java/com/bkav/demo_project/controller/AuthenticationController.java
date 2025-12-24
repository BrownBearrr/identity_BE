package com.bkav.demo_project.controller;

import com.bkav.demo_project.dto.request.AuthenticationRequest;
import com.bkav.demo_project.dto.request.IntrospectRequest;
import com.bkav.demo_project.dto.request.LogoutRequest;
import com.bkav.demo_project.dto.request.RefreshRequest;
import com.bkav.demo_project.dto.response.ApiResponse;
import com.bkav.demo_project.dto.response.AuthenticationResponse;
import com.bkav.demo_project.dto.response.IntrospectResponse;
import com.bkav.demo_project.service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {
    AuthenticationService authenticationService ;

    @PostMapping("/log-in")
    ApiResponse<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest request) {
        AuthenticationResponse authenticationResponse = authenticationService.authenticate(request) ;
        return ApiResponse.<AuthenticationResponse>builder().result(authenticationResponse).build() ;
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> introspect(@RequestBody IntrospectRequest request) throws ParseException, JOSEException {
        IntrospectResponse introspectResponse = authenticationService.introspect(request) ;
        return ApiResponse.<IntrospectResponse>builder().result(introspectResponse).build() ;
    }

    @PostMapping("/logout")
    ApiResponse<Void> logout(@RequestBody LogoutRequest request) throws ParseException, JOSEException {
        authenticationService.logout(request);
        return ApiResponse.<Void>builder().build() ;
    }

    @PostMapping("/refresh")
    ApiResponse<AuthenticationResponse> authenticate(@RequestBody RefreshRequest request)
            throws ParseException, JOSEException {
        var result = authenticationService.refreshToken(request);
        return ApiResponse.<AuthenticationResponse>builder().result(result).build();
    }

}
