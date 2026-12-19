// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
 */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "brekquater.api.strict=true")
class ApiQualityTest {

    @LocalServerPort
    private int port;

    @Test
    void theApiHasNoFindings() throws IOException {
        TemplateHttpClient client = new TemplateHttpClient(port);
        // CI checks this file with the Brekquater GitHub Action.
        Files.writeString(Path.of("target", "openapi.json"), client.get("/v3/api-docs").body());
        JsonNode assessment = TemplateHttpClient.json(client.get("/brekquater/api/assessment"));

        assertThat(assessment.get("status").asString()).isEqualTo("ASSESSED");
        // INFO findings are listed in the panel and never scored, so they do not fail the build.
        assertThat(assessment.get("findings"))
                .filteredOn(finding -> !finding.get("severity").asString().equals("INFO"))
                .isEmpty();
        assertThat(assessment.get("failedRules")).isEmpty();
    }
}
