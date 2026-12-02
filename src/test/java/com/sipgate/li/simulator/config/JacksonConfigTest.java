/*
 * SPDX-License-Identifier: MIT
 */
package com.sipgate.li.simulator.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.etsi.uri._03221.x1._2017._10.CreateDestinationResponse;
import org.etsi.uri._03221.x1._2017._10.OK;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import tools.jackson.databind.json.JsonMapper;

class JacksonConfigTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class))
    .withUserConfiguration(JacksonConfig.class);

  @Test
  void it_writes_x1_responses_with_jackson2_property_names() {
    contextRunner.run(context -> {
      final var response = new CreateDestinationResponse();
      response.setOK(OK.ACKNOWLEDGED_AND_COMPLETED);
      response.setX1TransactionId("tx-1");

      final var json = context.getBean(JsonMapper.class).writeValueAsString(response);

      assertThat(json).contains("\"ok\":\"ACKNOWLEDGED_AND_COMPLETED\"").contains("\"x1TransactionId\":\"tx-1\"");
    });
  }

  @Test
  void it_reads_x1_responses_with_jackson2_property_names() {
    contextRunner.run(context -> {
      final var response = context
        .getBean(JsonMapper.class)
        .readValue("{\"ok\":\"ACKNOWLEDGED_AND_COMPLETED\",\"x1TransactionId\":\"tx-1\"}", CreateDestinationResponse.class);

      assertThat(response.getOK()).isEqualTo(OK.ACKNOWLEDGED_AND_COMPLETED);
      assertThat(response.getX1TransactionId()).isEqualTo("tx-1");
    });
  }
}
