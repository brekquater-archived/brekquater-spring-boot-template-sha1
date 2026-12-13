// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

/**
 * Keeps the API's design clean. Strict mode makes the application refuse to start while a blocker finding exists, and
 * the test fails when a change adds any finding from the Brekquater API starter.
 *
 * <p>The POM runs it after the other tests, so that it sees their reports from this build.
 *
 * <p>BQ-TST-003 is off because it reads the previous build's report: after one failure, this test would
 * keep failing on its own report until a clean build.
 *
 * <p>BQ-DES-026 is off too: the template keeps no idempotency keys.
 *
 * <p>BQ-SEC-009 is off here because the template limits no rates, and documenting 429 would claim that it does. The
 * panel still lists it. Add a rate limit, document its 429 and turn the rule back on.
 */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {"brekquater.api.strict=true", "brekquater.api.rules.disabled=BQ-SEC-009,BQ-DES-026,BQ-TST-003"})
class ApiQualityTest {

    @LocalServerPort
    private int port;

    @Test
    void theApiHasNoFindings() {
        JsonNode assessment = TemplateHttpClient.json(new TemplateHttpClient(port).get("/brekquater/api/assessment"));

        assertThat(assessment.get("status").asString()).isEqualTo("ASSESSED");
        assertThat(assessment.get("findings")).isEmpty();
        assertThat(assessment.get("failedRules")).isEmpty();
    }
}
