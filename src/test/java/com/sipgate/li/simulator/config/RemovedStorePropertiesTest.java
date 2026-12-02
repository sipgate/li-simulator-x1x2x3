/*
 * SPDX-License-Identifier: MIT
 */
package com.sipgate.li.simulator.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.ssl.DefaultSslBundleRegistry;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.mock.env.MockEnvironment;

class RemovedStorePropertiesTest {

  private final DefaultSslBundleRegistry sslBundles = new DefaultSslBundleRegistry();

  RemovedStorePropertiesTest() {
    sslBundles.registerBundle("simulator", SslBundle.of(null));
    sslBundles.registerBundle("networkelement", SslBundle.of(null));
  }

  @ParameterizedTest
  @ValueSource(
    strings = {
      "SIPGATE_LI_SIMULATOR_CLIENTCERTKEYSTORE_PATH", "SIPGATE_LI_SIMULATOR_SERVERCERTTRUSTSTORE_PATH",
    }
  )
  void simulator_rejects_old_store_env_var(final String envVar) {
    assertThatIllegalStateException()
      .isThrownBy(() -> new SimulatorConfig().simulatorSslContext(sslBundles, environmentWithEnvVar(envVar)))
      .withMessageContaining("is no longer supported")
      .withMessageContaining("spring.ssl.bundle.pem.simulator");
  }

  @ParameterizedTest
  @ValueSource(
    strings = {
      "sipgate.li.simulator.clientCertKeyStore.path", "sipgate.li.simulator.server-cert-trust-store.path",
    }
  )
  void simulator_rejects_old_store_yaml_key(final String key) {
    assertThatIllegalStateException().isThrownBy(() ->
      new SimulatorConfig().simulatorSslContext(sslBundles, new MockEnvironment().withProperty(key, "/x"))
    );
  }

  @ParameterizedTest
  @ValueSource(
    strings = {
      "SIPGATE_LI_NETWORKELEMENT_CLIENTCERTKEYSTORE_PATH", "SIPGATE_LI_NETWORKELEMENT_SERVERCERTTRUSTSTORE_PATH",
    }
  )
  void network_element_rejects_old_store_env_var(final String envVar) {
    assertThatIllegalStateException()
      .isThrownBy(() -> new NetworkElementConfig().networkElementSslContext(sslBundles, environmentWithEnvVar(envVar)))
      .withMessageContaining("is no longer supported")
      .withMessageContaining("spring.ssl.bundle.pem.networkelement");
  }

  @Test
  void simulator_ignores_network_element_store_properties() {
    final var environment = environmentWithEnvVar("SIPGATE_LI_NETWORKELEMENT_CLIENTCERTKEYSTORE_PATH");
    assertThat(new SimulatorConfig().simulatorSslContext(sslBundles, environment)).isNotNull();
  }

  @Test
  void network_element_ignores_simulator_store_properties() {
    final var environment = environmentWithEnvVar("SIPGATE_LI_SIMULATOR_CLIENTCERTKEYSTORE_PATH");
    assertThat(new NetworkElementConfig().networkElementSslContext(sslBundles, environment)).isNotNull();
  }

  private static StandardEnvironment environmentWithEnvVar(final String name) {
    final var environment = new StandardEnvironment();
    environment
      .getPropertySources()
      .addFirst(new SystemEnvironmentPropertySource("test-systemEnvironment", Map.<String, Object>of(name, "/x")));
    return environment;
  }
}
