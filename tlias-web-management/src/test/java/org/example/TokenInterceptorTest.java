package org.example;

import org.example.interceptor.TokenInterceptor;
import org.example.utils.CurrentHolder;
import org.example.utils.JwtUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TokenInterceptorTest {
    private final TokenInterceptor interceptor = new TokenInterceptor();

    @AfterEach
    void clearContext() {
        CurrentHolder.remove();
    }

    @Test
    void rejectsMissingAndInvalidTokens() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(401, response.getStatus());

        request.addHeader("token", "invalid");
        response = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(401, response.getStatus());
        assertNull(CurrentHolder.getCurrentId());
    }

    @Test
    void propagatesUserAndCleansUpAfterRequest() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("token", JwtUtils.generateToken(Map.of("id", 42)));

        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertEquals(42, CurrentHolder.getCurrentId());
        interceptor.afterCompletion(request, response, new Object(), null);
        assertNull(CurrentHolder.getCurrentId());
    }
}
