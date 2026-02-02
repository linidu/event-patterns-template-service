package com.eventpatternstemplate.endpoint;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.eventpatternstemplate.endpoint.EventPatternsTemplatesEndpoint;
import com.eventpatternstemplate.exceptions.GlobalExceptionHandler;
import com.eventpatternstemplate.service.EventPatternsTemplateService;
import com.openapi.model.EventPatternTemplateRequestVM;
import com.openapi.model.EventPatternTemplateResponseVM;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class EventPatternsTemplatesEndpointTest {

  private static final String BASE_URL = "/api/{realm}/event-pattern-templates";
  private static final String TEST_REALM = "test-realm";

  @Mock private EventPatternsTemplateService eventPatternsTemplatesService;

  private EventPatternsTemplatesEndpoint endpoint;

  private MockMvc mockMvc;
  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());

    // Create endpoint with dependencies (ObjectMapper removed from constructor)
    endpoint = new EventPatternsTemplatesEndpoint(eventPatternsTemplatesService);

    MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();
    jsonConverter.setObjectMapper(objectMapper);

    StringHttpMessageConverter stringConverter = new StringHttpMessageConverter();

    mockMvc =
        MockMvcBuilders.standaloneSetup(endpoint)
            .setControllerAdvice(new GlobalExceptionHandler())
            .setMessageConverters(stringConverter, jsonConverter)
            .build();
  }

  @Test
  @DisplayName("Returns a XML file as string for rule engine event patterns")
  void getXMLRulesByGroup_Test() throws Exception {
    // Given
    String result =
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?><rules><rule name=\"test\"/></rules>";
    when(eventPatternsTemplatesService.getXmlRulesByGroup(anyString(), anyString(), any()))
        .thenReturn(result);

    // When/Then
    mockMvc
        .perform(
            get(BASE_URL + "/rules/xml", TEST_REALM)
                .param("groupBy", "Location")
                .accept(MediaType.APPLICATION_XML))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
        .andExpect(content().string(result));
  }

  @Test
  @DisplayName("Test unpublish an event pattern template rule")
  void unpublishEventPatternTemplate_Test() throws Exception {
    // Given
    String testEventPatternName = "TestEventPattern_Name";
    doNothing()
        .when(eventPatternsTemplatesService)
        .unpublishEventPatternTemplate(anyString(), anyString());

    // When/Then
    mockMvc
        .perform(
            post(BASE_URL + "/{testEventPatternName}/unpublish", TEST_REALM, testEventPatternName)
                .content("{}")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNoContent());
  }

  @Test
  @DisplayName("Should create event pattern template successfully")
  void createEventPatternTemplate_ShouldReturnCreated() throws Exception {
    // Given
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    Long createdId = 1L;

    when(eventPatternsTemplatesService.createEventPatternTemplate(
            anyString(), any(EventPatternTemplateRequestVM.class)))
        .thenReturn(createdId);

    // When/Then
    mockMvc
        .perform(
            post(BASE_URL, TEST_REALM)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andDo(print())
        .andExpect(status().isCreated())
        .andExpect(content().string("1"));
  }

  @Test
  @DisplayName("Should update event pattern template successfully")
  void updateEventPatternTemplate_ShouldReturnOk() throws Exception {
    // Given
    Long templateId = 1L;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setTitle("Updated Template");

    Long updatedId = 1L;

    when(eventPatternsTemplatesService.updateEventPatternTemplate(
            anyString(), any(Long.class), any(EventPatternTemplateRequestVM.class)))
        .thenReturn(updatedId);

    // When/Then
    mockMvc
        .perform(
            put(BASE_URL + "/{id}", TEST_REALM, templateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().string("1"));
  }

  @Test
  @DisplayName("Should get event pattern template by ID successfully")
  void getEventPatternTemplateById_ShouldReturnTemplate() throws Exception {
    // Given
    Long templateId = 1L;
    EventPatternTemplateResponseVM response = createSampleTemplate();

    when(eventPatternsTemplatesService.getTemplateById(eq(TEST_REALM), eq(templateId)))
        .thenReturn(response);

    // When/Then
    mockMvc
        .perform(get(BASE_URL + "/{id}", TEST_REALM, templateId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.title").value("Test Template"))
        .andExpect(jsonPath("$.threshold").value(5))
        .andExpect(jsonPath("$.duration").value(10));
  }

  @Test
  @DisplayName("Should return paginated results with default parameters")
  void shouldReturnPaginatedResultsWithDefaultParameters() throws Exception {
    // Given
    EventPatternTemplateResponseVM template = createSampleTemplate();
    Page<EventPatternTemplateResponseVM> page =
        new PageImpl<>(Collections.singletonList(template), PageRequest.of(0, 20), 1);

    when(eventPatternsTemplatesService.searchEventPatternTemplates(
            eq(TEST_REALM), any(), any(), any(), any(), any(Pageable.class)))
        .thenReturn(page);

    // When/Then
    mockMvc
        .perform(get(BASE_URL, TEST_REALM))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.data").isArray())
        .andExpect(jsonPath("$.content.data[0].id").value(1))
        .andExpect(jsonPath("$.content.totalNumber").value(1))
        .andExpect(jsonPath("$.content.totalPages").value(1))
        .andExpect(jsonPath("$.content.size").value(20))
        .andExpect(jsonPath("$.content.page").value(1));
  }

  @Test
  @DisplayName("Should filter results by title")
  void shouldFilterByTitle() throws Exception {
    // Given
    EventPatternTemplateResponseVM template = createSampleTemplate();
    Page<EventPatternTemplateResponseVM> page =
        new PageImpl<>(Collections.singletonList(template), PageRequest.of(0, 20), 1);

    when(eventPatternsTemplatesService.searchEventPatternTemplates(
            eq(TEST_REALM), eq("test"), any(), any(), any(), any(Pageable.class)))
        .thenReturn(page);

    // When/Then
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).param("searchBy", "test"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.data[0].title").value("Test Template"));
  }

  @Test
  @DisplayName("Should filter by fleet names")
  void shouldFilterByFleetNames() throws Exception {
    // Given
    EventPatternTemplateResponseVM template = createSampleTemplate();
    Page<EventPatternTemplateResponseVM> page =
        new PageImpl<>(Collections.singletonList(template), PageRequest.of(0, 20), 1);

    List<String> fleetNames = Arrays.asList("Fleet1", "Fleet2");

    when(eventPatternsTemplatesService.searchEventPatternTemplates(
            eq(TEST_REALM), any(), eq(fleetNames), any(), any(), any(Pageable.class)))
        .thenReturn(page);

    // When/Then
    mockMvc
        .perform(
            get(BASE_URL, TEST_REALM).param("fleetName", "Fleet1").param("fleetName", "Fleet2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.data[0].eventPatternFleets[0]").value("Fleet1"));
  }

  @Test
  @DisplayName("Should filter by groupBy options")
  void shouldFilterByGroupBy() throws Exception {
    // Given
    EventPatternTemplateResponseVM template = createSampleTemplate();
    template.setGroupBy("location"); // Single groupBy value in response
    Page<EventPatternTemplateResponseVM> page =
        new PageImpl<>(Collections.singletonList(template), PageRequest.of(0, 20), 1);

    when(eventPatternsTemplatesService.searchEventPatternTemplates(
            eq(TEST_REALM),
            any(),
            any(),
            eq(Collections.singletonList("location")),
            any(),
            any(Pageable.class)))
        .thenReturn(page);

    // When/Then
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).param("groupBy", "location"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.data[0].groupBy").value("location"));
  }

  @Test
  @DisplayName("Should filter by published status")
  void shouldFilterByPublishedStatus() throws Exception {
    // Given
    EventPatternTemplateResponseVM template = createSampleTemplate();
    Page<EventPatternTemplateResponseVM> page =
        new PageImpl<>(Collections.singletonList(template), PageRequest.of(0, 20), 1);

    List<Boolean> published = Collections.singletonList(true);

    when(eventPatternsTemplatesService.searchEventPatternTemplates(
            eq(TEST_REALM), any(), any(), any(), eq(published), any(Pageable.class)))
        .thenReturn(page);

    // When/Then
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).param("published", "true"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.data[0].published").value(true));
  }

  @Test
  @DisplayName("Should handle pagination parameters")
  void shouldHandlePaginationParameters() throws Exception {
    // Given
    EventPatternTemplateResponseVM template = createSampleTemplate();
    Page<EventPatternTemplateResponseVM> page =
        new PageImpl<>(Collections.singletonList(template), PageRequest.of(2, 10), 21);

    when(eventPatternsTemplatesService.searchEventPatternTemplates(
            eq(TEST_REALM), any(), any(), any(), any(), any(Pageable.class)))
        .thenReturn(page);

    // When/Then
    mockMvc
        .perform(get(BASE_URL, TEST_REALM).param("page", "3").param("pageSize", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.page").value(3))
        .andExpect(jsonPath("$.content.size").value(10))
        .andExpect(jsonPath("$.content.totalNumber").value(21));
  }

  @Test
  @DisplayName("Should handle sorting parameters")
  void shouldHandleSortingParameters() throws Exception {
    // Given
    EventPatternTemplateResponseVM template = createSampleTemplate();
    Page<EventPatternTemplateResponseVM> page =
        new PageImpl<>(
            Collections.singletonList(template),
            PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdTime")),
            1);

    when(eventPatternsTemplatesService.searchEventPatternTemplates(
            eq(TEST_REALM), any(), any(), any(), any(), any(Pageable.class)))
        .thenReturn(page);

    // When/Then
    mockMvc
        .perform(
            get(BASE_URL, TEST_REALM).param("sortBy", "CREATEDTIME").param("sortOrder", "DESC"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.data[0].title").value("Test Template"));
  }

  private EventPatternTemplateRequestVM createSampleRequestVM() {
    EventPatternTemplateRequestVM request = new EventPatternTemplateRequestVM();
    request.setTitle("Test Template");
    request.setRationale("Test Rationale");
    request.setGroupBy("location");
    request.setThreshold(5);
    request.setDuration(10);
    request.setEmailTemplateId(1L);
    request.setEventPatternFleets(Collections.singletonList("Fleet1"));
    return request;
  }

  private EventPatternTemplateResponseVM createSampleTemplate() {
    EventPatternTemplateResponseVM template = new EventPatternTemplateResponseVM();
    template.setId(1L);
    template.setTitle("Test Template");
    template.setRationale("Test Rationale");
    template.setGroupBy("location");
    template.setThreshold(5);
    template.setDuration(10);
    template.setPublished(true);
    template.setCreatedTime(Instant.now());
    template.setLastUpdatedTime(Instant.now());
    template.setEventPatternFleets(Collections.singletonList("Fleet1"));

    return template;
  }
}
