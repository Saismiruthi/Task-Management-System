
package com.example.taskmanagement.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PrincipalResolverConfigTest {

    private HandlerMethodArgumentResolver createResolver() {
        List<HandlerMethodArgumentResolver> resolvers = new ArrayList<>();
        new PrincipalResolverConfig().addArgumentResolvers(resolvers);
        return resolvers.get(0);
    }

    private Jwt createJwt() {
        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("10")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();
    }

    private MethodParameter parameter(
            String methodName,
            Class<?> parameterType
    ) throws Exception {
        Method method = TestController.class.getDeclaredMethod(
                methodName, parameterType
        );
        return new MethodParameter(method, 0);
    }

    static class TestController {

        public void jwtParameter(@AuthenticationPrincipal Jwt jwt) {}

        public void unannotatedParameter(Jwt jwt) {}

        public void annotatedStringParameter(
                @AuthenticationPrincipal String value
        ) {}
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void supportsAnnotatedJwtParameter() throws Exception {
        assertTrue(createResolver().supportsParameter(
                parameter("jwtParameter", Jwt.class)
        ));
    }

    @Test
    void rejectsUnannotatedJwtParameter() throws Exception {
        assertFalse(createResolver().supportsParameter(
                parameter("unannotatedParameter", Jwt.class)
        ));
    }

    @Test
    void rejectsAnnotatedNonJwtParameter() throws Exception {
        assertFalse(createResolver().supportsParameter(
                parameter("annotatedStringParameter", String.class)
        ));
    }

    @Test
    void resolvesJwtFromSecurityContext() throws Exception {
        Jwt jwt = createJwt();

        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jwt)
        );

        NativeWebRequest request = mock(NativeWebRequest.class);

        Object result = createResolver().resolveArgument(
                parameter("jwtParameter", Jwt.class),
                null,
                request,
                null
        );

        assertSame(jwt, result);
        verifyNoInteractions(request);
    }

    @Test
    void resolvesJwtFromRequestPrincipalWhenSecurityContextIsEmpty()
            throws Exception {
        Jwt jwt = createJwt();

        JwtAuthenticationToken authentication =
                new JwtAuthenticationToken(jwt);

        NativeWebRequest request = mock(NativeWebRequest.class);
        when(request.getUserPrincipal()).thenReturn(authentication);

        Object result = createResolver().resolveArgument(
                parameter("jwtParameter", Jwt.class),
                null,
                request,
                null
        );

        assertSame(jwt, result);
    }

    @Test
    void returnsNullWhenNoJwtPrincipalExists() throws Exception {
        NativeWebRequest request = mock(NativeWebRequest.class);
        when(request.getUserPrincipal()).thenReturn(null);

        Object result = createResolver().resolveArgument(
                parameter("jwtParameter", Jwt.class),
                null,
                request,
                null
        );

        assertNull(result);
    }
}
