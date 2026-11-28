
package com.certiverify.auth.config;

import com.certiverify.auth.filter.JwtAuthenticationFilter;
import com.certiverify.auth.service.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityConfigTest.ProtectedEndpoint.class)
@AutoConfigureMockMvc(addFilters = true)
@Import({
    SecurityConfig.class,
    JwtAuthenticationFilter.class,
    SecurityConfigTest.TestEndpoints.class
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @WithAnonymousUser
    void healthEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void nonHealthEndpointRemainsProtected() throws Exception {
        mockMvc.perform(get("/protected"))
                .andExpect(status().isUnauthorized());
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class TestEndpoints {
        @Bean
        ProtectedEndpoint protectedEndpoint() {
            return new ProtectedEndpoint();
        }
    }

    @RestController
    static class ProtectedEndpoint {

        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }

        @GetMapping("/protected")
        String protectedEndpoint() {
            return "protected";
        }
    }
}
