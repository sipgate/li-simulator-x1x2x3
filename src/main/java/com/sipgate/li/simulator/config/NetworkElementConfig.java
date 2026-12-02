/*
 * SPDX-License-Identifier: MIT
 */
package com.sipgate.li.simulator.config;

import javax.net.ssl.SSLContext;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class NetworkElementConfig {

  /**
   * TLS of the simulated network element that delivers X2 PDUs to the simulator itself ({@code POST /sip}): SSL bundle
   * {@code spring.ssl.bundle.pem.networkelement}.
   */
  @Bean
  SSLContext networkElementSslContext(final SslBundles sslBundles, final Environment environment) {
    RemovedStoreProperties.reject(environment, "sipgate.li.network-element", "networkelement");
    return sslBundles.getBundle("networkelement").createSslContext();
  }
}
