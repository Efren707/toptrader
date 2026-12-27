package com.toptrader.backend.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Verifies rate limits behind a proxy whose client IP header is trusted (ADR 0052). */
@SpringBootTest(properties = "toptrader.client-ip-header=CF-Connecting-IP")
@AutoConfigureMockMvc
class RateLimitTrustedHeaderTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void register_keysOnTrustedHeaderAndIgnoresForwardedFor() throws Exception {
    for (int i = 0; i < 5; i++) {
      register("203.0.113.60", "198.51.100." + i).andExpect(status().isBadRequest());
    }

    register("203.0.113.60", "198.51.100.99").andExpect(status().isTooManyRequests());
    register("203.0.113.61", "198.51.100.99").andExpect(status().isBadRequest());
  }

  private ResultActions register(String connectingIp, String forwardedFor) throws Exception {
    return mockMvc.perform(
        post("/auth/register")
            .header("CF-Connecting-IP", connectingIp)
            .header("X-Forwarded-For", forwardedFor)
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {"email":"trusted-header@example.com","username":"trustedheader","password":"short"}
                """));
  }
}
