/*
 * SPDX-License-Identifier: MIT
 */
package com.sipgate.li.simulator.config;

import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;

/**
 * The PKCS12/JKS store properties were replaced by PEM SSL bundles. A leftover setting would otherwise be ignored silently
 * and the context would start without the configured certificate.
 */
final class RemovedStoreProperties {

  private RemovedStoreProperties() {}

  /**
   * @param prefix the former {@code @ConfigurationProperties} prefix, e.g. {@code sipgate.li.simulator}
   * @param bundle the SSL bundle replacing the stores
   * @throws IllegalStateException if a former store path is still configured
   */
  static void reject(final Environment environment, final String prefix, final String bundle) {
    final var binder = Binder.get(environment);
    for (final var store : new String[] { "client-cert-key-store", "server-cert-trust-store" }) {
      final var property = prefix + "." + store + ".path";
      if (binder.bind(property, String.class).isBound()) {
        throw new IllegalStateException(
          property + " is no longer supported; use spring.ssl.bundle.pem." + bundle + ".* (see README)"
        );
      }
    }
  }
}
