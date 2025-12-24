package com.bkav.demo_project.service;

import com.bkav.demo_project.dto.request.AuthenticationRequest;
import com.bkav.demo_project.dto.request.IntrospectRequest;
import com.bkav.demo_project.dto.request.LogoutRequest;
import com.bkav.demo_project.dto.request.RefreshRequest;
import com.bkav.demo_project.dto.response.AuthenticationResponse;
import com.bkav.demo_project.dto.response.IntrospectResponse;
import com.bkav.demo_project.entity.Customer;
import com.bkav.demo_project.entity.InvalidatedToken;
import com.bkav.demo_project.exception.AppException;
import com.bkav.demo_project.exception.ErrorCode;
import com.bkav.demo_project.repository.CustomerRepository;
import com.bkav.demo_project.repository.InvalidatedTokenRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
    InvalidatedTokenRepository invalidatedTokenRepository;
    CustomerRepository customerRepository ;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected long REFRESHABLE_DURATION;

    public AuthenticationResponse authenticate (AuthenticationRequest request) {
        var customer = customerRepository.findByCustomername(request.getUsername()).orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOTFOUND)) ;

        PasswordEncoder passwordEncoder= new BCryptPasswordEncoder(10) ;
        boolean authenticated = passwordEncoder.matches(request.getPassword(),  customer.getPassword());

        if(!authenticated) throw new AppException(ErrorCode.UN_AUTHENTICATED) ;

        String token = generateToken(customer) ;

        return AuthenticationResponse.builder()
                .authenticated(authenticated)
                .token(token)
                .build();
    }

    public IntrospectResponse introspect(IntrospectRequest request)  throws JOSEException, ParseException {
        String token = request.getToken();
        boolean isValid = true ;
        try {
           verifyToken(token,false) ;
        }catch (AppException e) {
            isValid = false;
        }

        return IntrospectResponse.builder()
                .valid(isValid)
                .build();

    }

    public void logout (LogoutRequest request) throws ParseException, JOSEException {
        try {
            SignedJWT signToken = verifyToken(request.getToken() , true) ;
            String jti = signToken.getJWTClaimsSet().getJWTID() ;
            Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime() ;

            InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                    .expiryTime(expiryTime)
                    .id(jti)
                    .build();

            invalidatedTokenRepository.save(invalidatedToken) ;
        } catch (AppException e) {
            log.info("Token already expired");
        }
    }

    public AuthenticationResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException {
        SignedJWT signedJWT = verifyToken(request.getToken() , true) ;
        String jti = signedJWT.getJWTClaimsSet().getJWTID() ;
        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime() ;

        InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                .id(jti)
                .expiryTime(expiryTime)
                .build() ;

        invalidatedTokenRepository.save(invalidatedToken) ;

        String customerName = signedJWT.getJWTClaimsSet().getSubject() ;

        Customer customer = customerRepository.findByCustomername(customerName).orElseThrow(()->new AppException(ErrorCode.UN_AUTHENTICATED)) ;

        String token = generateToken(customer) ;

        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    private String generateToken(Customer customer){
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512) ;

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(customer.getCustomername())
                .issuer("demo.com")
                .issueTime(new Date())
                .expirationTime(new Date(Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(customer))
                .build() ;

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create token", e);
            throw new RuntimeException(e);
        }
    }

    private SignedJWT verifyToken (String token , boolean isRefresh)  throws JOSEException, ParseException {
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        var verified = signedJWT.verify(verifier);

        Date expiryTime = (isRefresh)
                ? new Date(signedJWT.getJWTClaimsSet().getIssueTime().toInstant().plus(REFRESHABLE_DURATION,ChronoUnit.SECONDS).toEpochMilli())
                : signedJWT.getJWTClaimsSet().getExpirationTime() ;

        if (!(verified && signedJWT.getJWTClaimsSet().getExpirationTime().after(new Date()))) throw new AppException(ErrorCode.UN_AUTHENTICATED);

        if (invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) throw new AppException(ErrorCode.UN_AUTHENTICATED);

        return signedJWT ;
    }

    private String buildScope(Customer customer) {
        StringJoiner stringJoiner = new StringJoiner(" ");

        if (!CollectionUtils.isEmpty(customer.getRoles())) {
            customer.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName()); // / gán prefix
                if (!CollectionUtils.isEmpty(role.getPermissions())) {
                    role.getPermissions().forEach(permission -> {
                        stringJoiner.add(permission.getName());
                    });
                }
            });
        }
        return stringJoiner.toString();
    }




}
