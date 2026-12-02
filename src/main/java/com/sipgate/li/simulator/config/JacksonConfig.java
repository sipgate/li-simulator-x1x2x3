/*
 * SPDX-License-Identifier: MIT
 */
package com.sipgate.li.simulator.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

  /** Keeps the JSON property names of the REST API as they were with Jackson 2, see {@link LegacyAccessorNaming}. */
  @Bean
  JsonMapperBuilderCustomizer legacyAccessorNamingCustomizer() {
    return builder -> builder.accessorNaming(new LegacyAccessorNaming());
  }
}
