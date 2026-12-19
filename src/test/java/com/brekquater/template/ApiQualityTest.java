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
 * the test fails when a change adds a finding that counts towards the score (BLOCKER, MAJOR or MINOR).
 *
 * <p>The POM runs it after the other tests, so that it sees their reports from this build.
 *
 * <p>BQ-TST-003 is off because it reads the previous build's report: after one failure, this test would
 * keep failing on its own report until a clean build.
 */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {"brekquater.api.strict=true", "brekquater.api.rules.disabled=BQ-TST-003"})
class ApiQualityTest {

    @LocalServerPort
    private int port;

    @Test
    void theApiHasNoFindings() {
        JsonNode assessment = TemplateHttpClient.json(new TemplateHttpClient(port).get("/brekquater/api/assessment"));

        assertThat(assessment.get("status").asString()).isEqualTo("ASSESSED");
        // INFO findings are listed in the panel and never scored, so they do not fail the build.
        assertThat(assessment.get("findings"))
                .filteredOn(finding -> !finding.get("severity").asString().equals("INFO"))
                .isEmpty();
        assertThat(assessment.get("failedRules")).isEmpty();
    }
}
