package com.google.adk.tools;

import static com.google.common.truth.Truth.assertThat;

import com.google.adk.models.LlmRequest;
import com.google.adk.testing.TestLlm;
import com.google.common.collect.ImmutableList;
import com.google.genai.types.GenerateContentConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public final class GoogleSearchAgentToolTest {

  @Test
  public void create_createsAgent() {
    GoogleSearchAgentTool tool = GoogleSearchAgentTool.create(new TestLlm(ImmutableList.of()));
    assertThat(tool.getAgent().name()).isEqualTo("google_search_agent");
    assertThat(((LlmAgent) tool.getAgent()).tools().blockingGet())
        .containsExactly(GoogleSearchTool.INSTANCE);
  }

  @Test
  public void testGoogleSearchToolWithLatestModel() {
    var tool = new GoogleSearchTool();
    var working = LlmRequest.builder()
        .config(GenerateContentConfig.builder().build())
        .model("gemini-2.5-flash").build();
    tool.processLlmRequest(working.toBuilder(), null).blockingAwait();
    System.out.println("PASS: gemini-2.5-flash");
    try {
      var broken = LlmRequest.builder()
          .config(GenerateContentConfig.builder().build())
          .model("gemini-flash-latest").build();
      tool.processLlmRequest(broken.toBuilder(), null).blockingAwait();
      System.out.println("PASS: gemini-flash-latest");
      // If the above line doesn't throw an exception, the test fails.
      assertThat(false).isTrue();
    } catch (Exception e) {
      System.out.println("FAIL: " + e.getMessage());
      assertThat(e.getMessage()).isEqualTo("Google search tool is not supported for model gemini-flash-latest");
    }
  }
}
