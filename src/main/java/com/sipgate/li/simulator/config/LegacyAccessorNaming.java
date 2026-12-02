/*
 * SPDX-License-Identifier: MIT
 */
package com.sipgate.li.simulator.config;

import tools.jackson.databind.cfg.MapperConfig;
import tools.jackson.databind.introspect.AccessorNamingStrategy;
import tools.jackson.databind.introspect.AnnotatedClass;
import tools.jackson.databind.introspect.DefaultAccessorNamingStrategy;

/**
 * Derives property names from getters and setters the way Jackson 2 did by default: the leading run of upper-case
 * letters is lower-cased, so {@code getOK()} becomes {@code ok} and {@code getXId()} becomes {@code xid}.
 *
 * <p>Jackson 3 keeps such runs ({@code OK}, {@code XId}) and has no switch to turn that off. The X1 types from
 * li-lib-x1x2x3 are JAXB-generated with exactly these getters, so without this strategy the JSON of the simulator's
 * REST API would change for every client built against an earlier version.
 */
public class LegacyAccessorNaming extends DefaultAccessorNamingStrategy.Provider {

  @Override
  public AccessorNamingStrategy forPOJO(final MapperConfig<?> config, final AnnotatedClass valueClass) {
    return new Strategy(config, valueClass, _setterPrefix, _getterPrefix, _isGetterPrefix, _baseNameValidator);
  }

  private static final class Strategy extends DefaultAccessorNamingStrategy {

    private Strategy(
      final MapperConfig<?> config,
      final AnnotatedClass forClass,
      final String mutatorPrefix,
      final String getterPrefix,
      final String isGetterPrefix,
      final BaseNameValidator baseNameValidator
    ) {
      super(config, forClass, mutatorPrefix, getterPrefix, isGetterPrefix, baseNameValidator);
    }

    @Override
    protected String stdManglePropertyName(final String basename, final int offset) {
      final int end = basename.length();
      if (end == offset) {
        return null;
      }

      final var name = new StringBuilder(end - offset);
      for (int i = offset; i < end; i++) {
        final char c = basename.charAt(i);
        final char lower = Character.toLowerCase(c);
        if (c == lower) {
          return name.append(basename, i, end).toString();
        }
        name.append(lower);
      }
      return name.toString();
    }
  }
}
