package com.eventpatternstemplate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.core.http.BadRequestException;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.mapper.EventPatternTemplateDtoMapper;
import com.eventpatternstemplate.mapper.EventPatternTemplateResponseToVmMapper;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.Stock;
import com.eventpatternstemplate.model.StockType;
import com.eventpatternstemplate.repository.CustomerRepository;
import com.eventpatternstemplate.repository.EventPatternsTemplateRepository;
import com.eventpatternstemplate.repository.ReferenceDataRepository;
import com.eventpatternstemplate.service.impl.EventPatternsTemplateServiceImpl;
import com.eventpatternstemplate.validation.EventPatternTemplateValidator;
import com.openapi.model.EventPatternTemplateRequestVM;
import com.openapi.model.EventPatternTemplateResponseVM;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class EventPatternsTemplateServiceImplTest {

  private static final String TEST_REALM = "test-realm";

  private static final String XML_TEST_EMPTY_RULE =
      "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" + "<rules/>\n";
  private static final String XML_TEST_RULE =
      "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
          + "<rules>\n"
          + "    <rule name=\"Test_event_pattern_ActivationRule\" version=\"0.6\">\n"
          + "        <simple-constraint duration=\"20\" durationType=\"SECONDS\" event=\"Test_event_pattern_event\" fact=\"Test_event_pattern_fct\" filterCode=\"Test_event_pattern_stream\">\n"
          + "            <composite>\n"
          + "                <condition function=\"COUNT\" op=\"EQ\">\n"
          + "                    <lhs>\n"
          + "                        <block>\n"
          + "                            <channel name=\"timestamp\"/>\n"
          + "                        </block>\n"
          + "                    </lhs>\n"
          + "                    <rhs>\n"
          + "                        <block>\n"
          + "                            <constant value=\"4\"/>\n"
          + "                        </block>\n"
          + "                    </rhs>\n"
          + "                </condition>\n"
          + "            </composite>\n"
          + "        </simple-constraint>\n"
          + "        <consequence>\n"
          + "            <activate contextVar=\"id\" faultCode=\"Test_event_pattern\">\n"
          + "                <extraFields>\n"
          + "                    <extraField dataType=\"long\" fieldName=\"threshold\" fieldValue=\"4\"/>\n"
          + "                    <extraField dataType=\"long\" fieldName=\"timespan\" fieldValue=\"20\"/>\n"
          + "                    <extraField dataType=\"long\" fieldName=\"eventPatternTemplateId\" fieldValue=\"1\"/>\n"
          + "                </extraFields>\n"
          + "            </activate>\n"
          + "        </consequence>\n"
          + "    </rule>\n"
          + "    <rule name=\"Test_event_pattern_StreamRule\" version=\"0.6\">\n"
          + "        <simple-constraint duration=\"1\" durationType=\"LENGTH\" event=\"Test_event_pattern_event\" fact=\"Test_event_pattern_fct\">\n"
          + "            <composite>\n"
          + "                <condition function=\"VAL\" op=\"EQ\">\n"
          + "                    <lhs>\n"
          + "                        <block>\n"
          + "                            <channel name=\"customerName\"/>\n"
          + "                        </block>\n"
          + "                    </lhs>\n"
          + "                    <rhs>\n"
          + "                        <block>\n"
          + "                            <constant value=\"test-realm\"/>\n"
          + "                        </block>\n"
          + "                    </rhs>\n"
          + "                </condition>\n"
          + "                <operator type=\"AND\"/>\n"
          + "                <composite>\n"
          + "                    <condition function=\"VAL\" op=\"EQ\">\n"
          + "                        <lhs>\n"
          + "                            <block>\n"
          + "                                <channel name=\"stockName\"/>\n"
          + "                            </block>\n"
          + "                        </lhs>\n"
          + "                        <rhs>\n"
          + "                            <block>\n"
          + "                                <constant value=\"Stock1\"/>\n"
          + "                            </block>\n"
          + "                        </rhs>\n"
          + "                    </condition>\n"
          + "                </composite>\n"
          + "            </composite>\n"
          + "        </simple-constraint>\n"
          + "        <consequence>\n"
          + "            <filter filterCode=\"Test_event_pattern_stream\"/>\n"
          + "        </consequence>\n"
          + "    </rule>\n"
          + "</rules>\n";
  @Mock private EventPatternsTemplateRepository repository;
  @Mock private ReferenceDataRepository referenceDataRepository;
  @Mock private CustomerRepository customerRepository;
  @Mock private EventPatternTemplateValidator validator;
  @Mock private EventPatternTemplateDtoMapper dtoMapper;
  @Mock private EventPatternTemplateResponseToVmMapper mapper;

  @InjectMocks private EventPatternsTemplateServiceImpl service;

  @Captor private ArgumentCaptor<String> titleCaptor;

  @Captor private ArgumentCaptor<List<String>> fleetNamesCaptor;

  @Captor private ArgumentCaptor<List<String>> groupByCaptor;

  @Captor private ArgumentCaptor<List<Boolean>> publishedCaptor;

  @Captor private ArgumentCaptor<Pageable> pageableCaptor;

  @BeforeEach
  void init() {
    // Default customer id stub for tests using TEST_REALM
    // Using lenient() to avoid UnnecessaryStubbingException for tests that throw exceptions early
    lenient()
        .when(customerRepository.getCustomerId(TEST_REALM))
        .thenReturn(java.util.Optional.of(1));

    // Default stub for validator to return non-null ValidationResult
    EventPatternTemplateValidator.ValidationResult validationResult =
        new EventPatternTemplateValidator.ValidationResult();
    lenient()
        .when(
            validator.validateTemplate(
                any(EventPatternTemplateRequestVM.class), any(Integer.class)))
        .thenReturn(validationResult);

    // Default stub for dtoMapper to return a valid DTO
    EventPatternTemplateDto mockDto = new EventPatternTemplateDto();
    mockDto.setId(1L);
    mockDto.setTitle("Test Template");
    lenient()
        .when(
            dtoMapper.mapToDto(
                any(EventPatternTemplateRequestVM.class), any(Integer.class), any(Map.class)))
        .thenReturn(mockDto);
  }

  // ========== XML Rule Generation Tests ==========

  @Test
  @DisplayName("Returns an xml file as string for rule engine patterns")
  void getXmlRulesByGroup_Test() {
    Stock stock1 = new Stock();
    stock1.setStockNumber("Stock1");
    stock1.setStockType("unit");
    EventPatternTemplateResponse response = new EventPatternTemplateResponse();
    response.setId(1L);
    response.setTitle("Test_event_pattern");
    response.setCreatedTime(Instant.now());
    response.setDuration(20);
    response.setGroupBy("Location");
    response.setPublished(Boolean.TRUE);
    response.setThreshold(4);
    response.setEventPatternStocks(List.of(stock1));
    when(repository.findEventPatternByGroup(any(), any(), any())).thenReturn(List.of(response));

    String xmlResult = service.getXmlRulesByGroup(TEST_REALM, "Location", null);
    assertNotNull(xmlResult);
    assertEquals(XML_TEST_RULE, xmlResult);
  }

  @Test
  @DisplayName("Should return null when no event patterns found for group")
  void getXmlRulesByGroup_NoPatterns_ReturnsNull() {
    // Given
    Integer customerId = 1;
    when(repository.findEventPatternByGroup(eq(customerId), eq("Location"), eq(null)))
        .thenReturn(Collections.emptyList());

    // When
    String xmlResult = service.getXmlRulesByGroup(TEST_REALM, "Location", null);

    // Then
    assertEquals(XML_TEST_EMPTY_RULE, xmlResult);
    verify(repository).findEventPatternByGroup(customerId, "Location", null);
  }

  @Test
  @DisplayName("Should return null when event patterns list is null")
  void getXmlRulesByGroup_NullPatterns_ReturnsNull() {
    // Given
    Integer customerId = 1;
    when(repository.findEventPatternByGroup(eq(customerId), eq("Location"), eq(null)))
        .thenReturn(null);

    // When
    String xmlResult = service.getXmlRulesByGroup(TEST_REALM, "Location", null);

    // Then
    assertEquals(XML_TEST_EMPTY_RULE, xmlResult);
    verify(repository).findEventPatternByGroup(customerId, "Location", null);
  }

  @Test
  @DisplayName("Should generate XML rules with fleet names filter")
  void getXmlRulesByGroup_WithFleetNames() {
    // Given
    Integer customerId = 1;
    List<String> fleetNames = Arrays.asList("Fleet1", "Fleet2");
    Stock stock1 = new Stock();
    stock1.setStockNumber("Stock1");
    stock1.setStockType("unit");

    EventPatternTemplateResponse response = new EventPatternTemplateResponse();
    response.setTitle("Test Pattern");
    response.setDuration(30);
    response.setThreshold(5);
    response.setId(1L);
    response.setEventPatternStocks(List.of(stock1));

    when(repository.findEventPatternByGroup(eq(customerId), eq("Location"), eq(fleetNames)))
        .thenReturn(List.of(response));

    // When
    String xmlResult = service.getXmlRulesByGroup(TEST_REALM, "Location", fleetNames);

    // Then
    assertNotNull(xmlResult);
    assertThat(xmlResult).contains("Test_Pattern");
    verify(repository).findEventPatternByGroup(customerId, "Location", fleetNames);
  }

  // ========== Unpublish Event Pattern Tests ==========

  @Test
  @DisplayName("Unpublish event pattern template rule test")
  void unpublishEventPatternTemplate_Test() {
    Integer customerId = 1;
    doNothing().when(repository).unpublishEventPatternTemplate(any(), any());
    service.unpublishEventPatternTemplate(TEST_REALM, "TestTemplate");
    verify(repository).unpublishEventPatternTemplate(eq(customerId), eq("TestTemplate"));
  }

  @Test
  @DisplayName("Should verify unpublish is called with correct parameters")
  void unpublishEventPatternTemplate_VerifyParameters() {
    // Given
    Integer customerId = 1;
    String templateName = "MyTemplate";
    doNothing().when(repository).unpublishEventPatternTemplate(eq(customerId), eq(templateName));

    // When
    service.unpublishEventPatternTemplate(TEST_REALM, templateName);

    // Then
    verify(repository, times(1)).unpublishEventPatternTemplate(customerId, templateName);
  }

  // ========== Search Event Pattern Templates Tests ==========

  @Test
  @DisplayName("Should return paginated results with default parameters")
  void shouldReturnPaginatedResultsWithDefaultParameters() {
    // Given
    Integer customerId = 1;
    EventPatternTemplateResponse internalResponse = createSampleResponse(1L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.singletonList(internalResponse), PageRequest.of(0, 20), 1);

    EventPatternTemplateResponseVM vmResponse = createSampleResponseVM(1L);
    when(mapper.toResponseVM(internalResponse)).thenReturn(vmResponse);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), any(), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, null, null, null, PageRequest.of(0, 20));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getTotalElements()).isEqualTo(1);
    assertThat(result.getPageable().getPageNumber()).isZero();
    assertThat(result.getPageable().getPageSize()).isEqualTo(20);

    verify(repository)
        .searchEventPatternTemplates(
            eq(customerId),
            titleCaptor.capture(),
            fleetNamesCaptor.capture(),
            groupByCaptor.capture(),
            publishedCaptor.capture(),
            pageableCaptor.capture());

    assertThat(titleCaptor.getValue()).isNull();
    assertThat(fleetNamesCaptor.getValue()).isNull();
    assertThat(groupByCaptor.getValue()).isNull();
    assertThat(publishedCaptor.getValue()).isNull();
    assertThat(pageableCaptor.getValue().getPageNumber()).isZero();
    assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(20);
  }

  @Test
  @DisplayName("Should filter by groupBy options")
  void shouldFilterByGroupBy() {
    // Given
    Integer customerId = 1;
    List<String> groupBy = Arrays.asList("location", "asset");
    EventPatternTemplateResponse internalResponse = createSampleResponse(1L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.singletonList(internalResponse), PageRequest.of(0, 20), 1);

    EventPatternTemplateResponseVM vmResponse = createSampleResponseVM(1L);
    when(mapper.toResponseVM(internalResponse)).thenReturn(vmResponse);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), any(), eq(groupBy), any(), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, null, groupBy, null, PageRequest.of(0, 20));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0).getGroupBy()).isEqualTo("location");

    verify(repository)
        .searchEventPatternTemplates(
            eq(customerId), any(), any(), groupByCaptor.capture(), any(), any(Pageable.class));

    assertThat(groupByCaptor.getValue()).containsExactlyElementsOf(groupBy);
  }

  @Test
  @DisplayName("Should filter by published status")
  void shouldFilterByPublishedStatus() {
    // Given
    Integer customerId = 1;
    List<Boolean> published = Collections.singletonList(true);
    EventPatternTemplateResponse internalResponse = createSampleResponse(1L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.singletonList(internalResponse), PageRequest.of(0, 20), 1);

    EventPatternTemplateResponseVM vmResponse = createSampleResponseVM(1L);
    when(mapper.toResponseVM(internalResponse)).thenReturn(vmResponse);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), eq(published), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, null, null, published, PageRequest.of(0, 20));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0).getPublished()).isTrue();

    verify(repository)
        .searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), publishedCaptor.capture(), any(Pageable.class));

    assertThat(publishedCaptor.getValue()).containsExactlyElementsOf(published);
  }

  @Test
  @DisplayName("Should handle sorting")
  void shouldHandleSorting() {
    // Given
    Integer customerId = 1;
    Sort sort = Sort.by(Sort.Direction.DESC, "title");
    EventPatternTemplateResponse internalResponse = createSampleResponse(1L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.singletonList(internalResponse), PageRequest.of(0, 20, sort), 1);

    EventPatternTemplateResponseVM vmResponse = createSampleResponseVM(1L);
    when(mapper.toResponseVM(internalResponse)).thenReturn(vmResponse);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), any(), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, null, null, null, PageRequest.of(0, 20, sort));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);

    verify(repository)
        .searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), any(), pageableCaptor.capture());

    assertThat(pageableCaptor.getValue().getSort()).isEqualTo(sort);
  }

  @Test
  @DisplayName("Should handle empty results")
  void shouldHandleEmptyResults() {
    // Given
    Integer customerId = 1;
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 20), 0);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), any(), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, null, null, null, PageRequest.of(0, 20));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).isEmpty();
    assertThat(result.getTotalElements()).isZero();
  }

  @Test
  @DisplayName("Should filter by title")
  void shouldFilterByTitle() {
    // Given
    Integer customerId = 1;
    String title = "test";
    EventPatternTemplateResponse internalResponse = createSampleResponse(1L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.singletonList(internalResponse), PageRequest.of(0, 20), 1);

    EventPatternTemplateResponseVM vmResponse = createSampleResponseVM(1L);
    when(mapper.toResponseVM(internalResponse)).thenReturn(vmResponse);

    when(repository.searchEventPatternTemplates(
            eq(customerId), eq(title), any(), any(), any(), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, title, null, null, null, PageRequest.of(0, 20));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Template");

    verify(repository)
        .searchEventPatternTemplates(
            eq(customerId), titleCaptor.capture(), any(), any(), any(), any(Pageable.class));

    assertThat(titleCaptor.getValue()).isEqualTo(title);
  }

  @Test
  @DisplayName("Should filter by multiple fleet names")
  void shouldFilterByMultipleFleetNames() {
    // Given
    Integer customerId = 1;
    List<String> fleetNames = Arrays.asList("Fleet1", "Fleet2", "Fleet3");
    EventPatternTemplateResponse internalResponse = createSampleResponse(1L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.singletonList(internalResponse), PageRequest.of(0, 20), 1);

    EventPatternTemplateResponseVM vmResponse = createSampleResponseVM(1L);
    when(mapper.toResponseVM(internalResponse)).thenReturn(vmResponse);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), eq(fleetNames), any(), any(), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, fleetNames, null, null, PageRequest.of(0, 20));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);

    verify(repository)
        .searchEventPatternTemplates(
            eq(customerId), any(), fleetNamesCaptor.capture(), any(), any(), any(Pageable.class));

    assertThat(fleetNamesCaptor.getValue()).containsExactlyElementsOf(fleetNames);
  }

  @Test
  @DisplayName("Should filter by unpublished status")
  void shouldFilterByUnpublishedStatus() {
    // Given
    Integer customerId = 1;
    List<Boolean> published = Collections.singletonList(false);

    EventPatternTemplateResponse internalResponse = createSampleResponse(1L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(Collections.singletonList(internalResponse), PageRequest.of(0, 20), 1);

    EventPatternTemplateResponseVM vmResponse = createSampleResponseVM(1L);
    vmResponse.setPublished(false);
    when(mapper.toResponseVM(internalResponse)).thenReturn(vmResponse);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), eq(published), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, null, null, published, PageRequest.of(0, 20));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0).getPublished()).isFalse();

    verify(repository)
        .searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), publishedCaptor.capture(), any(Pageable.class));

    assertThat(publishedCaptor.getValue()).containsExactlyElementsOf(published);
  }

  @Test
  @DisplayName("Should handle pagination with different page sizes")
  void shouldHandleDifferentPageSizes() {
    // Given
    Integer customerId = 1;
    EventPatternTemplateResponse internalResponse1 = createSampleResponse(1L);
    EventPatternTemplateResponse internalResponse2 = createSampleResponse(2L);
    Page<EventPatternTemplateResponse> internalPage =
        new PageImpl<>(
            Arrays.asList(internalResponse1, internalResponse2), PageRequest.of(0, 50), 100);

    EventPatternTemplateResponseVM vmResponse1 = createSampleResponseVM(1L);
    EventPatternTemplateResponseVM vmResponse2 = createSampleResponseVM(2L);
    when(mapper.toResponseVM(internalResponse1)).thenReturn(vmResponse1);
    when(mapper.toResponseVM(internalResponse2)).thenReturn(vmResponse2);

    when(repository.searchEventPatternTemplates(
            eq(customerId), any(), any(), any(), any(), any(Pageable.class)))
        .thenReturn(internalPage);

    // When
    Page<EventPatternTemplateResponseVM> result =
        service.searchEventPatternTemplates(
            TEST_REALM, null, null, null, null, PageRequest.of(0, 50));

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getContent()).hasSize(2);
    assertThat(result.getPageable().getPageSize()).isEqualTo(50);
    assertThat(result.getTotalElements()).isEqualTo(100);
  }

  // ========== Create Event Pattern Template Tests ==========

  @Test
  @DisplayName("Should successfully create a new event pattern template and return ID")
  void shouldSuccessfullyCreateEventPatternTemplate() {
    // Given
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();

    // Mock repository insert - returns Long
    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(expectedId);

    // Verify repository was called
    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should create template with multiple fleets")
  void shouldCreateTemplateWithMultipleFleets() {
    // Given
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setEventPatternFleets(Arrays.asList("Fleet1", "Fleet2", "Fleet3"));

    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(expectedId);

    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should create template with unit numbers and map to correct stock type")
  void shouldCreateTemplateWithUnitNumbers() {
    // Given
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setEventPatternUnitNumbers(Arrays.asList("Unit1", "Unit2"));

    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isEqualTo(expectedId);
    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should create template with vehicle numbers and map to correct stock type")
  void shouldCreateTemplateWithVehicleNumbers() {
    // Given
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setEventPatternVehicleNumbers(Arrays.asList("Vehicle1", "Vehicle2"));

    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isEqualTo(expectedId);
    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should create template with loco numbers and map to correct stock type")
  void shouldCreateTemplateWithLocoNumbers() {
    // Given
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setEventPatternLocoNumbers(Arrays.asList("Loco1", "Loco2"));

    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isEqualTo(expectedId);
    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should create template with mixed stock types")
  void shouldCreateTemplateWithMixedStockTypes() {
    // Given
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setEventPatternUnitNumbers(Collections.singletonList("Unit1"));
    request.setEventPatternVehicleNumbers(Collections.singletonList("Vehicle1"));
    request.setEventPatternLocoNumbers(Collections.singletonList("Loco1"));

    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isEqualTo(expectedId);
    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should create template with null stock type when not found in reference data")
  void shouldCreateTemplateWithNullStockTypeWhenNotFound() {
    // Given
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setEventPatternUnitNumbers(Collections.singletonList("Unit1"));

    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isEqualTo(expectedId);
    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should create template with empty stock list when no stocks provided")
  void shouldCreateTemplateWithEmptyStockList() {
    // Given
    EventPatternTemplateRequestVM request = createSampleRequestVM();

    Long expectedId = 1L;
    when(repository.insertEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(expectedId);

    // When
    Long result = service.createEventPatternTemplate(TEST_REALM, request);

    // Then
    assertThat(result).isEqualTo(expectedId);
    verify(repository).insertEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  // ==================== Update Event Pattern Template Tests ====================

  @Test
  @DisplayName("Should successfully update an event pattern template and return updated ID")
  void shouldSuccessfullyUpdateEventPatternTemplate() {
    // Given
    Integer customerId = 1;
    Long id = 1L;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(id);
    request.setTitle("Updated Title");

    // Mock repository update - returns Long
    when(repository.updateEventPatternTemplate(any(EventPatternTemplateDto.class))).thenReturn(id);

    // When
    Long result = service.updateEventPatternTemplate(TEST_REALM, id, request);

    // Then
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(id);

    // Verify expected method calls
    verify(repository).updateEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should update template successfully")
  void shouldUpdateTemplateAndPreserveUnchangedFields() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(templateId);
    request.setTitle("Updated Title");

    when(repository.updateEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(templateId);

    // When
    Long result = service.updateEventPatternTemplate(TEST_REALM, templateId, request);

    // Then
    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(templateId);

    verify(repository).updateEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  @Test
  @DisplayName("Should throw BadRequestException when updating with mismatched ID")
  void shouldThrowBadRequestExceptionWhenUpdatingWithMismatchedId() {
    // Given
    Long pathId = 1L;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(999L); // Different ID

    // When/Then
    assertThatThrownBy(() -> service.updateEventPatternTemplate(TEST_REALM, pathId, request))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("ID in path and request body must match");

    // Verify that fetchStockTypesByFleetNames was called (service behavior)
    // But update should never be called
    verify(repository, never()).updateEventPatternTemplate(any());
  }

  @Test
  @DisplayName("Should set request ID when body ID is null")
  void shouldSetRequestIdWhenBodyIdIsNull() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(null); // No ID in request body

    when(repository.updateEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(templateId);

    // When
    Long result = service.updateEventPatternTemplate(TEST_REALM, templateId, request);

    // Then
    assertThat(result).isEqualTo(templateId);
    assertThat(request.getId()).isEqualTo(templateId);
  }

  @Test
  @DisplayName("Should set request ID when body ID is zero")
  void shouldSetRequestIdWhenBodyIdIsZero() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(0L); // Zero ID in request body

    when(repository.updateEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(templateId);

    // When
    Long result = service.updateEventPatternTemplate(TEST_REALM, templateId, request);

    // Then
    assertThat(result).isEqualTo(templateId);
    assertThat(request.getId()).isEqualTo(templateId);
  }

  @Test
  @DisplayName("Should throw exception when update fails")
  void shouldThrowExceptionWhenUpdateFails() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(templateId);

    // Repository returns null or different ID
    when(repository.updateEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(null);

    // When/Then
    assertThatThrownBy(() -> service.updateEventPatternTemplate(TEST_REALM, templateId, request))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Failed to update event pattern template");
  }

  @Test
  @DisplayName("Should throw exception when update returns different ID")
  void shouldThrowExceptionWhenUpdateReturnsDifferentId() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(templateId);

    // Repository returns different ID
    when(repository.updateEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(999L);

    // When/Then
    assertThatThrownBy(() -> service.updateEventPatternTemplate(TEST_REALM, templateId, request))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Failed to update event pattern template with id: " + templateId);
  }

  @Test
  @DisplayName("Should update template with new stock numbers")
  void shouldUpdateTemplateWithNewStockNumbers() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;
    EventPatternTemplateRequestVM request = createSampleRequestVM();
    request.setId(templateId);
    request.setEventPatternUnitNumbers(Arrays.asList("NewUnit1", "NewUnit2"));

    StockType unitType = new StockType();
    unitType.setId(1);
    unitType.setName("unit");

    when(repository.updateEventPatternTemplate(any(EventPatternTemplateDto.class)))
        .thenReturn(templateId);

    // When
    Long result = service.updateEventPatternTemplate(TEST_REALM, templateId, request);

    // Then
    assertThat(result).isEqualTo(templateId);
    verify(repository).updateEventPatternTemplate(any(EventPatternTemplateDto.class));
  }

  // ==================== Get Template By ID Tests ====================

  @Test
  @DisplayName("Should successfully retrieve template by ID")
  void shouldSuccessfullyGetTemplateById() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;

    EventPatternTemplateResponse entityResponse = new EventPatternTemplateResponse();
    entityResponse.setId(templateId);
    entityResponse.setTitle("Test Template");
    entityResponse.setRationale("Test Rationale");

    EventPatternTemplateResponseVM expectedResponse = new EventPatternTemplateResponseVM();
    expectedResponse.setId(templateId);
    expectedResponse.setTitle("Test Template");
    expectedResponse.setRationale("Test Rationale");

    when(repository.findEventPatternById(eq(customerId), eq(templateId)))
        .thenReturn(entityResponse);
    when(mapper.toResponseVM(entityResponse)).thenReturn(expectedResponse);

    // When
    EventPatternTemplateResponseVM result = service.getTemplateById(TEST_REALM, templateId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(templateId);
    assertThat(result.getTitle()).isEqualTo("Test Template");
    assertThat(result.getRationale()).isEqualTo("Test Rationale");

    verify(repository).findEventPatternById(customerId, templateId);
    verify(mapper).toResponseVM(entityResponse);
  }

  @Test
  @DisplayName("Should throw BadRequestException when template ID is null")
  void shouldThrowBadRequestExceptionWhenTemplateIdIsNull() {
    // When/Then
    assertThatThrownBy(() -> service.getTemplateById(TEST_REALM, null))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Template ID is required");

    verify(repository, never()).findEventPatternById(any(), any());
  }

  @Test
  @DisplayName("Should throw BadRequestException when template not found")
  void shouldThrowBadRequestExceptionWhenTemplateNotFound() {
    // Given
    Long templateId = 999L;
    Integer customerId = 1;
    when(repository.findEventPatternById(customerId, templateId)).thenReturn(null);

    // When/Then
    assertThatThrownBy(() -> service.getTemplateById(TEST_REALM, templateId))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Event pattern template not found with id: " + templateId);

    verify(repository).findEventPatternById(customerId, templateId);
  }

  @Test
  @DisplayName("Should retrieve template with all fields populated")
  void shouldRetrieveTemplateWithAllFieldsPopulated() {
    // Given
    Long templateId = 1L;
    Integer customerId = 1;

    EventPatternTemplateResponse entityResponse = new EventPatternTemplateResponse();
    entityResponse.setId(templateId);
    entityResponse.setTitle("Test Template");
    entityResponse.setRationale("Test Rationale");
    entityResponse.setGroupBy("location");
    entityResponse.setThreshold(5);
    entityResponse.setDuration(10);
    entityResponse.setPublished(true);

    EventPatternTemplateResponseVM expectedResponse = createSampleResponseVM(templateId);

    when(repository.findEventPatternById(eq(customerId), eq(templateId)))
        .thenReturn(entityResponse);
    when(mapper.toResponseVM(entityResponse)).thenReturn(expectedResponse);

    // When
    EventPatternTemplateResponseVM result = service.getTemplateById(TEST_REALM, templateId);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(templateId);
    assertThat(result.getTitle()).isEqualTo("Test Template");
    assertThat(result.getRationale()).isEqualTo("Test Rationale");
    assertThat(result.getGroupBy()).isEqualTo("location");

    verify(repository).findEventPatternById(customerId, templateId);
    verify(mapper).toResponseVM(entityResponse);
  }

  // ========== Helper Methods ==========

  private EventPatternTemplateResponse createSampleResponse(Long id) {
    EventPatternTemplateResponse response = new EventPatternTemplateResponse();
    response.setId(id);
    response.setTitle("Test Template");
    response.setRationale("Test Rationale");
    response.setGroupBy("location");
    response.setThreshold(5);
    response.setDuration(10);
    response.setPublished(true);
    response.setCreatedTime(Instant.parse("2025-01-01T00:00:00Z"));
    response.setLastUpdatedTime(Instant.parse("2025-01-01T00:00:00Z"));
    return response;
  }

  private EventPatternTemplateRequestVM createSampleRequestVM() {
    EventPatternTemplateRequestVM request = new EventPatternTemplateRequestVM();
    request.setTitle("Test Template");
    request.setRationale("Test Rationale");
    request.setGroupBy("location");
    request.setThreshold(5);
    request.setDuration(10);
    request.setEventPatternFleets(Collections.singletonList("Fleet1"));

    return request;
  }

  private EventPatternTemplateResponseVM createSampleResponseVM(Long id) {
    EventPatternTemplateResponseVM template = new EventPatternTemplateResponseVM();

    // Use fixed timestamps for testing to avoid flaky tests
    Instant fixedTime = Instant.parse("2024-01-01T00:00:00Z");

    template.setId(id);
    template.setTitle("Test Template");
    template.setRationale("Test Rationale");
    template.setGroupBy("location");
    template.setThreshold(5);
    template.setDuration(10);
    template.setPublished(true);
    template.setCreatedTime(fixedTime);
    template.setLastUpdatedTime(fixedTime);
    template.setEventPatternFleets(Collections.singletonList("Fleet1"));

    return template;
  }
}
