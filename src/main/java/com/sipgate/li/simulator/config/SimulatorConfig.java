/*
 * SPDX-License-Identifier: MIT
 */
package com.sipgate.li.simulator.config;

import com.sipgate.li.lib.x1.client.X1Client;
import com.sipgate.li.lib.x1.client.X1ClientBuilder;
import com.sipgate.li.lib.x1.client.X1RequestFactory;
import com.sipgate.li.lib.x2x3.server.X2X3Decoder;
import com.sipgate.li.lib.x2x3.server.X2X3Server;
import com.sipgate.li.simulator.x2x3.X2X3Memory;
import java.net.URI;
import javax.net.ssl.SSLContext;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@ConfigurationProperties(prefix = "sipgate.li.simulator")
public class SimulatorConfig {

  private static final Logger LOGGER = LoggerFactory.getLogger(SimulatorConfig.class);

  private URI targetUri;
  private String admfIdentifier;

  private X2X3ServerConfig x2X3ServerConfig;

  public void setTargetUri(final URI targetUri) {
    this.targetUri = targetUri;
  }

  public void setAdmfIdentifier(final String admfIdentifier) {
    this.admfIdentifier = admfIdentifier;
  }

  public void setX2X3Server(final X2X3ServerConfig x2X3ServerConfig) {
    this.x2X3ServerConfig = x2X3ServerConfig;
  }

  public X2X3ServerConfig getX2X3ServerConfig() {
    return x2X3ServerConfig;
  }

  @Bean
  public X1RequestFactory x1RequestFactory() throws DatatypeConfigurationException {
    return new X1RequestFactory(DatatypeFactory.newInstance(), targetUri.getHost(), admfIdentifier);
  }

  @Bean
  public X1Client x1Client(final SSLContext simulatorSslContext) {
    LOGGER.info("Attempting to create connections to {}.", targetUri);
    return X1ClientBuilder.newBuilder().withTarget(targetUri).withContext(simulatorSslContext).build();
  }

  @Bean
  public X2X3Server x2X3Server(final SSLContext simulatorSslContext, final X2X3Memory x2X3Memory) {
    return new X2X3Server(
      x2X3ServerConfig.sslEnabled ? simulatorSslContext : null,
      new X2X3Decoder(x2X3ServerConfig.maxHeaderLength, x2X3ServerConfig.maxPayloadLength)
    ).addConsumer(x2X3Memory);
  }

  /** TLS for X1 to the network element and for the X2/X3 server: SSL bundle {@code spring.ssl.bundle.pem.simulator}. */
  @Bean
  SSLContext simulatorSslContext(final SslBundles sslBundles, final Environment environment) {
    RemovedStoreProperties.reject(environment, "sipgate.li.simulator", "simulator");
    return sslBundles.getBundle("simulator").createSslContext();
  }

  public record X2X3ServerConfig(int maxHeaderLength, int maxPayloadLength, int port, boolean sslEnabled) {}
}
