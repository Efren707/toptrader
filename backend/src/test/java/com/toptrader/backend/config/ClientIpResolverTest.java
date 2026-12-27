package com.toptrader.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/** Verifies which address rate limits are keyed on (ADR 0052). */
class ClientIpResolverTest {

  private static final String CONNECTION_IP = "192.0.2.1";
  private static final String CLIENT_IP = "203.0.113.50";

  private final ClientIpResolver withHeader = new ClientIpResolver("CF-Connecting-IP");

  @Test
  void noHeaderConfigured_usesConnectionAndIgnoresHeaders() {
    MockHttpServletRequest request = request();
    request.addHeader("X-Forwarded-For", CLIENT_IP);
    request.addHeader("CF-Connecting-IP", CLIENT_IP);

    assertThat(new ClientIpResolver("").resolve(request)).isEqualTo(CONNECTION_IP);
  }

  @Test
  void headerConfigured_usesIt() {
    MockHttpServletRequest request = request();
    request.addHeader("X-Forwarded-For", "198.51.100.1");
    request.addHeader("CF-Connecting-IP", CLIENT_IP);

    assertThat(withHeader.resolve(request)).isEqualTo(CLIENT_IP);
  }

  @Test
  void headerConfiguredButMissing_usesConnectionNotAnotherHeader() {
    MockHttpServletRequest request = request();
    request.addHeader("X-Forwarded-For", CLIENT_IP);

    assertThat(withHeader.resolve(request)).isEqualTo(CONNECTION_IP);
  }

  @Test
  void headerConfiguredButBlank_usesConnection() {
    MockHttpServletRequest request = request();
    request.addHeader("CF-Connecting-IP", " ");

    assertThat(withHeader.resolve(request)).isEqualTo(CONNECTION_IP);
  }

  private static MockHttpServletRequest request() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setRemoteAddr(CONNECTION_IP);
    return request;
  }
}
