package com.toptrader.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Finds the client IP that rate limits are keyed on (ADR 0052).
 *
 * <p>Only the one header named by {@code toptrader.client-ip-header} is trusted, and it must be one
 * that the proxy in front of the app always overwrites. With no header configured, or when the
 * request lacks it, the direct connection's address is used: that can put several clients in one
 * bucket, but it never lets a client choose its own.
 */
@Component
public class ClientIpResolver {

  private final String trustedHeader;

  public ClientIpResolver(@Value("${toptrader.client-ip-header:}") String trustedHeader) {
    this.trustedHeader = trustedHeader.trim();
  }

  public String resolve(HttpServletRequest request) {
    if (trustedHeader.isEmpty()) {
      return request.getRemoteAddr();
    }
    String clientIp = request.getHeader(trustedHeader);
    if (clientIp == null || clientIp.isBlank()) {
      return request.getRemoteAddr();
    }
    return clientIp.trim();
  }
}
