package com.eventpatternstemplate.endpoint;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventpatternstemplate.endpoint.GroupByEndpoint;
import com.eventpatternstemplate.exceptions.GlobalExceptionHandler;
import com.eventpatternstemplate.exceptions.ResourceNotFoundException;
import com.eventpatternstemplate.model.GroupByResponse;
import com.eventpatternstemplate.service.GroupByService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GroupByEndpointTest {

  private static final String BASE_URL = "/api/{realm}/event-pattern-templates/group-by";
  private static final String TEST_REALM = "testRealm";

  @Mock private GroupByService groupByService;
  @InjectMocks private GroupByEndpoint endpoint;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(endpoint)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  @DisplayName(
      "GET /api/{realm}/event-pattern-templates/group-by - validates response format and mapping")
  void getAllGroupByOptions_validatesResponseFormatAndMapping() throws Exception {
    // Arrange
    List<GroupByResponse> serviceResponses =
        List.of(new GroupByResponse(1, "Fleet"), new GroupByResponse(2, "Train"));
    when(groupByService.getAllGroupByOptions(eq(TEST_REALM))).thenReturn(serviceResponses);

    // Act & Assert
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$[*].id").exists())
        .andExpect(jsonPath("$[*].name").exists())
        .andExpect(jsonPath("$").value(org.hamcrest.Matchers.hasSize(2)));
  }

  @Test
  @DisplayName(
      "GET /api/{realm}/event-pattern-templates/group-by?name=Fleet - validates single item response")
  void getGroupByByName_validatesSingleItemResponse() throws Exception {
    // Arrange
    String name = "Fleet";
    GroupByResponse serviceResponse = new GroupByResponse(1, name);
    when(groupByService.getGroupByByName(eq(TEST_REALM), eq(name))).thenReturn(serviceResponse);

    // Act & Assert
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).param("name", name).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$").value(org.hamcrest.Matchers.hasSize(1)))
        .andExpect(jsonPath("$[0]").exists());
  }

  @Test
  @DisplayName(
      "GET /api/{realm}/event-pattern-templates/group-by?name=Unknown - validates error handling")
  void getGroupByByName_notFound_validatesErrorResponse() throws Exception {
    // Arrange
    String name = "Unknown";
    String errorMessage = "Group by option not found with name: " + name;
    when(groupByService.getGroupByByName(eq(TEST_REALM), eq(name)))
        .thenThrow(new ResourceNotFoundException(errorMessage));

    // Act & Assert
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).param("name", name).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound())
        .andExpect(
            result ->
                org.junit.jupiter.api.Assertions.assertEquals(
                    errorMessage, result.getResponse().getContentAsString()));
  }

  @Test
  @DisplayName(
      "GET /api/{realm}/event-pattern-templates/group-by with blank name - validates fallback to all options")
  void getGroupBy_blankName_validatesFallbackBehavior() throws Exception {
    // Arrange
    List<GroupByResponse> serviceResponses =
        List.of(new GroupByResponse(1, "Fleet"), new GroupByResponse(2, "Train"));
    when(groupByService.getAllGroupByOptions(eq(TEST_REALM))).thenReturn(serviceResponses);

    // Act & Assert - Test with both empty string and null
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).param("name", "").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray());

    mockMvc
        .perform(get(BASE_URL, TEST_REALM).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray());
  }
}
