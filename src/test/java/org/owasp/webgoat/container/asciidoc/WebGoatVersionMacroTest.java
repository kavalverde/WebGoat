/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.container.asciidoc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

import org.asciidoctor.Asciidoctor;
import org.asciidoctor.Options;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class WebGoatVersionMacroTest {

  @Test
  void rendersUnknownWithoutEnvironment() {
    try (var environment = mockStatic(EnvironmentExposure.class);
        var asciidoctor = Asciidoctor.Factory.create()) {
      environment.when(EnvironmentExposure::getEnv).thenReturn(null);
      asciidoctor.javaExtensionRegistry().inlineMacro("webGoatVersion", WebGoatVersionMacro.class);

      assertThat(asciidoctor.convert("webGoatVersion:version[]", Options.builder().build()))
          .contains("<p>unknown</p>");
    }
  }

  @Test
  void rendersConfiguredVersion() {
    try (var environment = mockStatic(EnvironmentExposure.class);
        var asciidoctor = Asciidoctor.Factory.create()) {
      environment
          .when(EnvironmentExposure::getEnv)
          .thenReturn(new MockEnvironment().withProperty("webgoat.build.version", "test-version"));
      asciidoctor.javaExtensionRegistry().inlineMacro("webGoatVersion", WebGoatVersionMacro.class);

      assertThat(asciidoctor.convert("webGoatVersion:version[]", Options.builder().build()))
          .contains("<p>test-version</p>");
    }
  }
}
