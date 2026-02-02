package com.eventpatternstemplate.service.impl;

import static com.domain.Constants.ID_KEY;

import com.nexala.spectrum.analysis.editor.beans.BooleanOperator;
import com.nexala.spectrum.analysis.editor.beans.BooleanOperator.BooleanOperatorValue;
import com.nexala.spectrum.analysis.editor.beans.Condition;
import com.nexala.spectrum.analysis.editor.beans.ConditionSequence;
import com.nexala.spectrum.analysis.editor.beans.ConsequenceExtraField;
import com.nexala.spectrum.analysis.editor.beans.CreateFaultConsequence;
import com.nexala.spectrum.analysis.editor.beans.ExprChannel;
import com.nexala.spectrum.analysis.editor.beans.ExprConstant;
import com.nexala.spectrum.analysis.editor.beans.FilterConsequence;
import com.nexala.spectrum.analysis.editor.beans.RootExprBlock;
import com.nexala.spectrum.analysis.editor.beans.Rule;
import com.nexala.spectrum.analysis.editor.beans.Rules;
import com.nexala.spectrum.analysis.editor.beans.SimpleConstraint;
import com.nexala.spectrum.rulebuilder.configuration.beans.Duration.Type;
import com.core.http.BadRequestException;
import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.dto.EventPatternTemplateDto;
import com.eventpatternstemplate.mapper.EventPatternTemplateDtoMapper;
import com.eventpatternstemplate.mapper.EventPatternTemplateResponseToVmMapper;
import com.eventpatternstemplate.model.EventPatternTemplateRequest;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.Category;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.ConsistNumber;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.EventTemplate;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.Fleet;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.Location;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.Milepost;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.Priority;
import com.eventpatternstemplate.model.EventPatternTemplateResponse.Stock;
import com.eventpatternstemplate.model.EventRecordTags;
import com.eventpatternstemplate.model.StockType;
import com.eventpatternstemplate.repository.CustomerRepository;
import com.eventpatternstemplate.repository.EventPatternsTemplateRepository;
import com.eventpatternstemplate.repository.ReferenceDataRepository;
import com.eventpatternstemplate.service.EventPatternsTemplateService;
import com.eventpatternstemplate.validation.EventPatternTemplateValidator;
import com.openapi.model.EventPatternTemplateRequestVM;
import com.openapi.model.EventPatternTemplateResponseVM;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventPatternsTemplateServiceImpl implements EventPatternsTemplateService {

  private static final String LHS = "lhs";
  private static final String RHS = "rhs";
  private static final String COUNT = "COUNT";
  private static final String VAL = "VAL";
  private static final String OP_EQ = "EQ";
  private final EventPatternsTemplateRepository eventPatternsTemplateRepository;
  private final ReferenceDataRepository referenceDataRepository;
  private final CustomerRepository customerRepository;
  private final EventPatternTemplateValidator validator;
  private final EventPatternTemplateDtoMapper dtoMapper;
  private final EventPatternTemplateResponseToVmMapper mapper;

  /**
   * Null-safe conversion of a validator result to a map. Returns an empty map when validationResult
   * is null to avoid NPEs in callers.
   *
   * @param validationResult the validation result (may be null)
   * @return map of entity IDs or empty map if null
   */
  private Map<String, List<Integer>> toMapOrEmpty(
      EventPatternTemplateValidator.ValidationResult validationResult) {
    return validationResult == null ? Collections.emptyMap() : validationResult.toMap();
  }

  @Override
  @Transactional
  public Long createEventPatternTemplate(String realm, EventPatternTemplateRequestVM request) {

    Integer customerId = getCustomerId(realm);

    // Step 1: Validate and get validated entity IDs
    EventPatternTemplateValidator.ValidationResult validationResult =
        validator.validateTemplate(request, customerId);

    // Step 2: Map to DTO using validated IDs
    EventPatternTemplateDto eptDto =
        dtoMapper.mapToDto(request, customerId, toMapOrEmpty(validationResult));

    // Step 3: Insert into repository
    return eventPatternsTemplateRepository.insertEventPatternTemplate(eptDto);
  }

  @Override
  @Transactional
  public Long updateEventPatternTemplate(
      String realm, Long id, EventPatternTemplateRequestVM updateRequest) {

    Integer customerId = getCustomerId(realm);

    Long bodyId = updateRequest.getId();
    if (bodyId == null || bodyId == 0L) {
      updateRequest.setId(id);
    } else if (!java.util.Objects.equals(id, bodyId)) {
      throw new BadRequestException("ID in path and request body must match");
    }

    // Step 1: Validate and get validated entity IDs
    EventPatternTemplateValidator.ValidationResult validationResult =
        validator.validateTemplate(updateRequest, customerId);

    // Step 2: Map to DTO using validated IDs
    EventPatternTemplateDto updateDto =
        dtoMapper.mapToDto(updateRequest, customerId, toMapOrEmpty(validationResult));

    // Step 3: Update in repository
    Long updatedId = eventPatternsTemplateRepository.updateEventPatternTemplate(updateDto);
    if (updatedId == null || !updatedId.equals(id)) {
      throw new BadRequestException("Failed to update event pattern template with id: " + id);
    }

    return updatedId;
  }

  @Override
  @Transactional(readOnly = true)
  public Page<EventPatternTemplateResponseVM> searchEventPatternTemplates(
      String realm,
      String title,
      List<String> fleetNames,
      List<String> groupBy,
      List<Boolean> published,
      Pageable pageable) {

    log.debug(
        "Searching event pattern templates with filters: realm={}, title={}, fleetNames={}, groupBy={}, published={}",
        realm,
        title,
        fleetNames,
        groupBy,
        published);
    Integer customerId = getCustomerId(realm);

    Page<EventPatternTemplateResponse> responsePage =
        eventPatternsTemplateRepository.searchEventPatternTemplates(
            customerId, title, fleetNames, groupBy, published, pageable);

    List<EventPatternTemplateResponseVM> responseList = new ArrayList<>();
    for (EventPatternTemplateResponse response : responsePage.getContent()) {
      responseList.add(mapper.toResponseVM(response));
    }

    return new PageImpl<>(responseList, pageable, responsePage.getTotalElements());
  }

  @Override
  public EventPatternTemplateResponseVM getTemplateById(String realm, Long id) {
    if (id == null) {
      throw new BadRequestException("Template ID is required");
    }

    Integer customerId = getCustomerId(realm);

    EventPatternTemplateResponse response =
        eventPatternsTemplateRepository.findEventPatternById(customerId, id);

    if (response == null) {
      throw new BadRequestException("Event pattern template not found with id: " + id);
    }

    return mapper.toResponseVM(response);
  }

  /**
   * Unpublish an event pattern template.
   *
   * @param realm Customer name.
   * @param eventTemplateName Event pattern template name.
   */
  @Override
  public void unpublishEventPatternTemplate(
      @NonNull String realm, @NonNull String eventTemplateName) {

    Integer customerId = getCustomerId(realm);
    eventPatternsTemplateRepository.unpublishEventPatternTemplate(customerId, eventTemplateName);
  }

  /**
   * Provide a generate XML rule engine file as a string for event patterns templates filtered by
   * event pattern groups and optional fleet names list. Would be used by rule engine, not intended
   * for external usage.
   *
   * @param realm Client name
   * @param eventPatternGroup Event pattern group
   * @param fleetNames Fleet names list
   * @return A rule engine XML file as a string
   */
  @Override
  public String getXmlRulesByGroup(
      @NonNull String realm, @NonNull String eventPatternGroup, List<String> fleetNames) {

    Integer customerId = getCustomerId(realm);
    List<EventPatternTemplateResponse> eventPatterns =
        eventPatternsTemplateRepository.findEventPatternByGroup(
            customerId, eventPatternGroup, fleetNames);

    return provideXmlRules(realm, eventPatterns);
  }

  /**
   * Provide an event pattern template xml rules payload.
   *
   * @param realm Client name
   * @param eventPatterns Event pattern template conditions
   * @return A rule engine XML file as a string
   */
  private String provideXmlRules(String realm, List<EventPatternTemplateResponse> eventPatterns) {
    List<Rule> rules = new ArrayList<>();
    if (eventPatterns != null && !eventPatterns.isEmpty()) {
      eventPatterns.stream()
          .forEach(
              eventPattern -> {
                rules.add(
                    buildEventPatternTimespanRule(
                        eventPattern.getId(),
                        eventPattern.getTitle(),
                        eventPattern.getDuration(),
                        eventPattern.getThreshold()));
                rules.add(
                    buildEventPatternSimpleRule(realm, eventPattern.getTitle(), eventPattern));
              });
    }

    Rules root = new Rules();
    root.setRules(rules);

    try {
      JAXBContext jc = JAXBContext.newInstance("com.nexala.spectrum.analysis.editor.beans");
      Marshaller m = jc.createMarshaller();
      m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
      StringWriter stringWriter = new StringWriter();
      m.marshal(root, stringWriter);
      return stringWriter.toString();
    } catch (JAXBException e) {
      log.error("Error generating XML rules: {}", e.getMessage());
    }
    return null;
  }

  /**
   * Build the main event pattern rules that counts the events from the stream and triggers an event
   * pattern based on the timespan and threshold value.
   *
   * @param name Event Pattern template name
   * @param timespanSeconds Event timespan
   * @param countValue Event threshold.
   * @return Returns a stream analysis rule object.
   */
  private Rule buildEventPatternTimespanRule(
      Long id, String name, Integer timespanSeconds, Integer countValue) {

    final String generatedRuleName = sanitizeString(name.trim());
    // add simple constraint
    SimpleConstraint simpleConstraint = new SimpleConstraint();
    simpleConstraint.setDurationType(Type.SECONDS);
    simpleConstraint.setDuration(timespanSeconds);
    simpleConstraint.setFilterCode(generatedRuleName + "_stream");
    simpleConstraint.setEventName(generatedRuleName + "_event");
    simpleConstraint.setFact(generatedRuleName + "_fct");

    ConditionSequence cs = ConditionSequence.newEmptySequence(null);
    cs.add(addSimpleCondition("timestamp", countValue.toString(), COUNT, OP_EQ));
    simpleConstraint.add(cs);

    ConsequenceExtraField threshold =
        new ConsequenceExtraField("threshold", "long", countValue.toString());
    ConsequenceExtraField timespan =
        new ConsequenceExtraField("timespan", "long", timespanSeconds.toString());
    ConsequenceExtraField patternTemplateId =
        new ConsequenceExtraField("eventPatternTemplateId", "long", id.toString());

    CreateFaultConsequence consequence = new CreateFaultConsequence();
    consequence.setFaultCode(name);
    consequence.setContextVar(ID_KEY);
    consequence.setParameters(List.of(threshold, timespan, patternTemplateId));

    Rule rule =
        new Rule(
            generatedRuleName + "_ActivationRule", List.of(simpleConstraint), List.of(consequence));

    return rule;
  }

  /**
   * Construct rule engine simple rule based on the event pattern conditions. The rule will be
   * published on event stream from where the timespan rule will count it.
   *
   * @param realm Customer
   * @param eventPatternName Pattern name.
   * @param eventPattern Event pattern properties.
   * @return Returns a stream analysis rule object.
   */
  private Rule buildEventPatternSimpleRule(
      String realm, String eventPatternName, EventPatternTemplateResponse eventPattern) {

    // compute conditions sequence
    ConditionSequence cs = ConditionSequence.newEmptySequence(null);
    cs.add(addSimpleCondition(EventRecordTags.REALM.getValue(), realm, VAL, OP_EQ));

    // add eventTemplates list to rule conditions
    List<EventTemplate> eventTemplateList =
        eventPattern.getEventPatternEventTemplates() != null
            ? eventPattern.getEventPatternEventTemplates()
            : List.of();

    // add event template filtering as a separate condition sequence
    int evTemplateSize = eventTemplateList.size();
    if (evTemplateSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csEventTemplate = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, evTemplateSize)
          .forEach(
              i -> {
                var eventTemplate = eventTemplateList.get(i);
                csEventTemplate.add(
                    addSimpleCondition(
                        EventRecordTags.EVENTTEMPLATENAME.getValue(),
                        eventTemplate.getTemplateName(),
                        VAL,
                        OP_EQ));
                // don't add operator at the end
                if (i < eventTemplateList.size() - 1) {
                  csEventTemplate.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csEventTemplate);
    }

    // add fleet list to rule conditions
    List<Fleet> fleetList =
        eventPattern.getEventPatternFleets() != null
            ? eventPattern.getEventPatternFleets()
            : List.of();
    int fleetSize = fleetList.size();
    if (fleetSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csFleet = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, fleetSize)
          .forEach(
              i -> {
                var fleet = fleetList.get(i);
                csFleet.add(
                    addSimpleCondition(
                        EventRecordTags.FLEETNAME.getValue(), fleet.getFleetName(), VAL, OP_EQ));
                // don't add operator at the end
                if (i < fleetList.size() - 1) {
                  csFleet.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csFleet);
    }

    // add consist numbers list to rule conditions
    List<ConsistNumber> consistNumberList =
        eventPattern.getEventPatternConsistNumbers() != null
            ? eventPattern.getEventPatternConsistNumbers()
            : List.of();
    int consistNumbersSize = consistNumberList.size();
    if (consistNumbersSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csConsistNumbers = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, consistNumbersSize)
          .forEach(
              i -> {
                var consistNumber = consistNumberList.get(i);
                csConsistNumbers.add(
                    addSimpleCondition(
                        EventRecordTags.CONSISTNUMBER.getValue(),
                        consistNumber.getConsistNumber(),
                        VAL,
                        OP_EQ));
                // don't add operator at the end
                if (i < consistNumberList.size() - 1) {
                  csConsistNumbers.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csConsistNumbers);
    }

    // add stock list to rule conditions
    List<Stock> stockList =
        eventPattern.getEventPatternStocks() != null
            ? eventPattern.getEventPatternStocks()
            : List.of();
    int stockSize = stockList.size();
    if (stockSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csStock = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, stockSize)
          .forEach(
              i -> {
                var stock = stockList.get(i);
                csStock.add(
                    addSimpleCondition(
                        EventRecordTags.STOCKNAME.getValue(), stock.getStockNumber(), VAL, OP_EQ));
                // don't add operator at the end
                if (i < stockList.size() - 1) {
                  csStock.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csStock);
    }

    // add stock groups list to rule conditions
    List<EventPatternTemplateResponse.StockGroup> stockGroupsList =
        eventPattern.getEventPatternStockGroups() != null
            ? eventPattern.getEventPatternStockGroups()
            : List.of();
    int stockGroupsSize = stockGroupsList.size();
    if (stockGroupsSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csStockGroups = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, stockGroupsSize)
          .forEach(
              i -> {
                var stockGroup = stockGroupsList.get(i);
                csStockGroups.add(
                    addSimpleCondition(
                        EventRecordTags.STOCKGROUPS.getValue(),
                        stockGroup.getStockGroup(),
                        VAL,
                        OP_EQ));
                // don't add operator at the end
                if (i < stockGroupsList.size() - 1) {
                  csStockGroups.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csStockGroups);
    }

    // add location list to rule conditions
    List<Location> locationList =
        eventPattern.getEventPatternLocations() != null
            ? eventPattern.getEventPatternLocations()
            : List.of();
    int locationSize = locationList.size();
    if (locationSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csLocation = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, locationSize)
          .forEach(
              i -> {
                var location = locationList.get(i);
                csLocation.add(
                    addSimpleCondition(
                        EventRecordTags.GPSLOCATIONNAME.getValue(),
                        location.getLocationName(),
                        VAL,
                        OP_EQ));
                // don't add operator at the end
                if (i < locationList.size() - 1) {
                  csLocation.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csLocation);
    }

    // add milepost list to rule conditions
    List<Milepost> milepostList =
        eventPattern.getEventPatternMileposts() != null
            ? eventPattern.getEventPatternMileposts()
            : List.of();
    int milepostSize = milepostList.size();
    if (milepostSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csMilepost = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, milepostSize)
          .forEach(
              i -> {
                var milepost = milepostList.get(i);
                csMilepost.add(
                    addSimpleCondition(
                        EventRecordTags.MILEPOSTNAME.getValue(),
                        milepost.getMilepostName(),
                        VAL,
                        OP_EQ));
                // don't add operator at the end
                if (i < milepostList.size() - 1) {
                  csMilepost.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csMilepost);
    }

    // add category list to rule conditions
    List<Category> categoryList =
        eventPattern.getEventPatternCategories() != null
            ? eventPattern.getEventPatternCategories()
            : List.of();
    int categoryListSize = categoryList.size();
    if (categoryListSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csCategory = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, categoryListSize)
          .forEach(
              i -> {
                var category = categoryList.get(i);
                csCategory.add(
                    addSimpleCondition(
                        EventRecordTags.CATEGORYNAME.getValue(),
                        category.getCategory(),
                        VAL,
                        OP_EQ));
                // don't add operator at the end
                if (i < categoryList.size() - 1) {
                  csCategory.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csCategory);
    }

    // add category list to rule conditions
    List<Priority> priorityList =
        eventPattern.getEventPatternPriorities() != null
            ? eventPattern.getEventPatternPriorities()
            : List.of();
    int priorityListSize = priorityList.size();
    if (priorityListSize > 0) {
      cs.add(addOperator(BooleanOperatorValue.AND));
      ConditionSequence csPriority = ConditionSequence.newEmptySequence(cs);
      IntStream.range(0, priorityListSize)
          .forEach(
              i -> {
                var priority = priorityList.get(i);
                csPriority.add(
                    addSimpleCondition(
                        EventRecordTags.PRIORITYNAME.getValue(),
                        priority.getPriority(),
                        VAL,
                        OP_EQ));
                // don't add operator at the end
                if (i < priorityList.size() - 1) {
                  csPriority.add(addOperator(BooleanOperatorValue.OR));
                }
              });
      cs.add(csPriority);
    }
    // add simple constraint
    final String generatedRuleName = sanitizeString(eventPatternName.trim());
    SimpleConstraint simpleConstraint = new SimpleConstraint();
    simpleConstraint.setDurationType(Type.LENGTH);
    simpleConstraint.setDuration(1);
    simpleConstraint.setEventName(generatedRuleName + "_event");
    simpleConstraint.setFact(generatedRuleName + "_fct");
    simpleConstraint.add(cs);

    FilterConsequence consequence = new FilterConsequence();
    consequence.setFilterCode(generatedRuleName + "_stream");

    Rule rule =
        new Rule(
            generatedRuleName + "_StreamRule", List.of(simpleConstraint), List.of(consequence));

    return rule;
  }

  private Condition addSimpleCondition(
      String channelName, String channelValue, String function, String operator) {

    Condition condition = new Condition();
    condition.setFunction(function);
    condition.setOperator(operator);

    ExprChannel exprChannel = new ExprChannel(channelName, null);
    ExprConstant exprConstant = new ExprConstant(channelValue, false);

    RootExprBlock rootLhExprBlock = new RootExprBlock();
    rootLhExprBlock.setExprElements(List.of(exprChannel));
    condition.setLhsExpression(rootLhExprBlock);

    RootExprBlock rootRhExprBlock = new RootExprBlock();
    rootRhExprBlock.setExprElements(List.of(exprConstant));
    condition.setRhsExpression(rootRhExprBlock);
    return condition;
  }

  private BooleanOperator addOperator(BooleanOperatorValue value) {
    BooleanOperator operator = new BooleanOperator();
    operator.setValue(value);
    return operator;
  }

  private static String sanitizeString(String input) {
    if (input == null) {
      return "";
    }
    return input.trim().replaceAll("[^a-zA-Z0-9_]+", "_").replaceAll("^_+|_+$", "");
  }

  /**
   * Map stock numbers from the request to EventPatternTemplateRequest.Stock objects. This method
   * consolidates unit numbers, vehicle numbers, and loco numbers into a single list.
   *
   * @param stockTypes List of allowed stock types for the selected fleets
   * @param request The event pattern template request containing stock numbers
   * @return List of Stock objects with stock numbers and types
   */
  private List<EventPatternTemplateRequest.Stock> mapStocksFromRequest(
      List<StockType> stockTypes, EventPatternTemplateRequestVM request) {

    List<EventPatternTemplateRequest.Stock> allStocks = new ArrayList<>();

    // Add unit numbers (stock type 1)
    if (request.getEventPatternUnitNumbers() != null
        && !request.getEventPatternUnitNumbers().isEmpty()) {
      allStocks.addAll(
          request.getEventPatternUnitNumbers().stream()
              .map(
                  unit -> {
                    EventPatternTemplateRequest.Stock stockDto =
                        new EventPatternTemplateRequest.Stock();
                    stockDto.setStockNumber(unit);
                    StockType unitType = getAllowedStockType(stockTypes, Constants.UNIT);
                    if (unitType != null) {
                      stockDto.setStockType(unitType.getId());
                    } else {
                      stockDto.setStockType(null);
                    }
                    return stockDto;
                  })
              .collect(Collectors.toList()));
    }

    // Add vehicle numbers
    if (request.getEventPatternVehicleNumbers() != null
        && !request.getEventPatternVehicleNumbers().isEmpty()) {
      allStocks.addAll(
          request.getEventPatternVehicleNumbers().stream()
              .map(
                  vehicle -> {
                    EventPatternTemplateRequest.Stock vehicleDto =
                        new EventPatternTemplateRequest.Stock();
                    StockType vehicleType = getAllowedStockType(stockTypes, Constants.VEHICLE);
                    vehicleDto.setStockNumber(vehicle);
                    if (vehicleType != null) {
                      vehicleDto.setStockType(vehicleType.getId());
                    } else {
                      vehicleDto.setStockType(null);
                    }
                    return vehicleDto;
                  })
              .collect(Collectors.toList()));
    }

    // Add loco numbers
    if (request.getEventPatternLocoNumbers() != null
        && !request.getEventPatternLocoNumbers().isEmpty()) {
      allStocks.addAll(
          request.getEventPatternLocoNumbers().stream()
              .map(
                  loco -> {
                    EventPatternTemplateRequest.Stock locoDto =
                        new EventPatternTemplateRequest.Stock();
                    StockType locoType = getAllowedStockType(stockTypes, Constants.LOCO);
                    locoDto.setStockNumber(loco);
                    if (locoType != null) {
                      locoDto.setStockType(locoType.getId());
                    } else {
                      locoDto.setStockType(null);
                    }
                    return locoDto;
                  })
              .collect(Collectors.toList()));
    }

    return allStocks;
  }

  /**
   * Get all stocks from the request based on the allowed stock types for the selected fleets.
   *
   * @param request The event pattern template request
   * @param customerId The customer ID
   * @return List of Stock objects
   */
  private List<EventPatternTemplateRequest.Stock> getAllStocks(
      EventPatternTemplateRequestVM request, Integer customerId) {
    List<StockType> stockTypes =
        referenceDataRepository.fetchStockTypesByFleetNames(
            request.getEventPatternFleets(), customerId);
    return mapStocksFromRequest(stockTypes, request);
  }

  /**
   * Get customer ID by realm, throw BadRequestException if not found.
   *
   * @param realm Customer realm
   * @return Customer ID
   */
  private Integer getCustomerId(String realm) {
    return customerRepository
        .getCustomerId(realm)
        .orElseThrow(() -> new BadRequestException("Customer not found: " + realm));
  }

  /**
   * Get the allowed stock type from the list of stock types by name.
   *
   * @param allowedStockTypes List of allowed stock types
   * @param stockTypeName Name of the stock type to find
   * @return StockType if found, null otherwise
   */
  private StockType getAllowedStockType(List<StockType> allowedStockTypes, String stockTypeName) {
    if (allowedStockTypes == null || stockTypeName == null) {
      return null;
    }
    for (StockType st : allowedStockTypes) {
      if (st.getName().equalsIgnoreCase(stockTypeName)) {
        return st;
      }
    }
    return null;
  }
}
