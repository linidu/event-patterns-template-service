package com.eventpatternstemplate.validation;

import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.exceptions.EventPatternTemplateValidationException;
import com.eventpatternstemplate.model.EventPatternTemplateRequest;
import com.eventpatternstemplate.model.StockType;
import com.eventpatternstemplate.repository.ReferenceDataRepository;
import com.openapi.model.EventPatternTemplateRequestVM;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

/**
 * Validator class for event pattern templates. Validates all entity references to ensure they exist
 * in their respective tables. This class is responsible ONLY for validation, not for mapping.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventPatternTemplateValidator {

  private final ReferenceDataRepository referenceDataRepository;

  /** Container for validation results including validated entity IDs. */
  @Data
  public static class ValidationResult {
    private List<Integer> fleetIds = new ArrayList<>();
    private List<Integer> consistIds = new ArrayList<>();
    private List<Integer> stockIds = new ArrayList<>();
    private List<Integer> stockGroupIds = new ArrayList<>();
    private List<Integer> categoryIds = new ArrayList<>();
    private List<Integer> priorityIds = new ArrayList<>();
    private List<Integer> eventTemplateIds = new ArrayList<>();
    private List<Integer> locationIds = new ArrayList<>();
    private List<Integer> milepostIds = new ArrayList<>();

    public Map<String, List<Integer>> toMap() {
      Map<String, List<Integer>> map = new HashMap<>();
      map.put("fleets", fleetIds);
      map.put("consists", consistIds);
      map.put("stocks", stockIds);
      map.put("stockGroups", stockGroupIds);
      map.put("categories", categoryIds);
      map.put("priorities", priorityIds);
      map.put("eventTemplates", eventTemplateIds);
      map.put("locations", locationIds);
      map.put("mileposts", milepostIds);
      return map;
    }
  }

  /**
   * Validate the EventPatternTemplateRequest for insert or update operations. This method only
   * performs validation and returns validated entity IDs.
   *
   * @param request the request to validate
   * @param customerId the customer ID
   * @return ValidationResult containing all validated entity IDs
   * @throws EventPatternTemplateValidationException if validation fails
   */
  public ValidationResult validateTemplate(
      EventPatternTemplateRequestVM request, Integer customerId) {
    List<String> errors = new ArrayList<>();
    ValidationResult result = new ValidationResult();

    // Extract fleet names once for reuse across validations
    List<String> fleetNames = request.getEventPatternFleets();

    // Validate all required fields
    validateTitle(request, errors, customerId);
    validateRationale(request, errors);
    validateThreshold(request, errors);
    validateDuration(request, errors);
    validateGroupBy(request.getGroupBy(), errors);

    // Validate and collect entity IDs
    if (!CollectionUtils.isEmpty(fleetNames)) {
      result.setFleetIds(validateFleetNames(fleetNames, errors, customerId));
    }

    if (!CollectionUtils.isEmpty(request.getEventPatternConsistNumbers())) {
      result.setConsistIds(
          validateConsistNumbers(
              request.getEventPatternConsistNumbers(), errors, customerId, fleetNames));
    }

    result.setStockIds(validateStocks(request, errors, customerId, fleetNames));

    if (!CollectionUtils.isEmpty(request.getEventPatternStockGroups())) {
      result.setStockGroupIds(
          validateStockGroups(request.getEventPatternStockGroups(), errors, customerId));
    }

    if (!CollectionUtils.isEmpty(request.getEventPatternCategories())) {
      result.setCategoryIds(
          validateCategories(request.getEventPatternCategories(), errors, customerId));
    }

    if (!CollectionUtils.isEmpty(request.getEventPatternPriorities())) {
      result.setPriorityIds(
          validatePriorities(request.getEventPatternPriorities(), errors, customerId));
    }

    if (!CollectionUtils.isEmpty(request.getEventPatternEventTemplates())) {
      result.setEventTemplateIds(
          validateEventTemplates(
              request.getEventPatternEventTemplates(), errors, customerId, fleetNames));
    }

    if (request.getEmailTemplateId() != null) {
      validateEmailTemplate(request.getEmailTemplateId(), errors, customerId);
    }

    if (!CollectionUtils.isEmpty(request.getEventPatternLocations())) {
      result.setLocationIds(
          validateLocations(request.getEventPatternLocations(), errors, customerId));
    }

    if (!CollectionUtils.isEmpty(request.getEventPatternMileposts())) {
      result.setMilepostIds(
          validateMileposts(request.getEventPatternMileposts(), errors, customerId));
    }

    // If any errors were found, throw a validation exception
    if (!errors.isEmpty()) {
      throw new EventPatternTemplateValidationException(String.join("\n", errors));
    }

    return result;
  }

  private void validateTitle(
      EventPatternTemplateRequestVM request, List<String> errors, Integer customerId) {
    if (request.getTitle() == null || request.getTitle().isEmpty()) {
      errors.add("Title is required");
      return;
    }

    if (request.getTitle().length() > Constants.MAX_TITLE_LENGTH) {
      errors.add("Title must not exceed " + Constants.MAX_TITLE_LENGTH + " characters");
      return;
    }

    boolean exists;
    if (request.getId() != null) {
      exists = referenceDataRepository.existsTitle(request.getTitle(), customerId, request.getId());
    } else {
      exists = referenceDataRepository.existsTitle(request.getTitle(), customerId);
    }
    if (exists) {
      errors.add("Title must be unique - duplicate title found: " + request.getTitle());
    }
  }

  private void validateRationale(EventPatternTemplateRequestVM request, List<String> errors) {
    if (request.getRationale() == null || request.getRationale().isEmpty()) {
      errors.add("Rationale is required");
      return;
    }

    if (request.getRationale().length() > Constants.MAX_RATIONALE_LENGTH) {
      errors.add("Rationale must not exceed " + Constants.MAX_RATIONALE_LENGTH + " characters");
    }
  }

  private void validateThreshold(EventPatternTemplateRequestVM request, List<String> errors) {
    if (request.getThreshold() == null) {
      errors.add("Threshold is required");
      return;
    }

    if (request.getThreshold() < Constants.MIN_THRESHOLD_VALUE
        || request.getThreshold() > Constants.MAX_THRESHOLD_VALUE) {
      errors.add(
          "Threshold must be between "
              + Constants.MIN_THRESHOLD_VALUE
              + " and "
              + Constants.MAX_THRESHOLD_VALUE);
    }
  }

  private void validateDuration(EventPatternTemplateRequestVM request, List<String> errors) {
    if (request.getDuration() == null || request.getDuration() <= 0) {
      errors.add("Duration must be a positive integer");
    }
  }

  private void validateGroupBy(String groupBy, List<String> errors) {
    if (groupBy == null || groupBy.isEmpty()) {
      errors.add("Group By is required");
      return;
    }

    boolean exists = referenceDataRepository.existsGroupBy(groupBy);
    if (!exists) {
      errors.add("Invalid groupBy value: " + groupBy + " - not found in group_by table");
    }
  }

  private void validateEmailTemplate(
      Long emailTemplateId, List<String> errors, Integer customerId) {
    if (emailTemplateId == null) {
      return;
    }

    boolean exists = referenceDataRepository.existsEmailTemplate(emailTemplateId, customerId);
    if (!exists) {
      errors.add(
          "Invalid email template ID: " + emailTemplateId + " - not found in email_template table");
    }
  }

  private List<Integer> validateFleetNames(
      List<String> fleetNames, List<String> errors, Integer customerId) {
    if (CollectionUtils.isEmpty(fleetNames)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validFleetMap =
        referenceDataRepository.getValidFleets(fleetNames, customerId);

    List<String> foundNames = new ArrayList<>(validFleetMap.values());
    List<String> notFoundFleets =
        fleetNames.stream().filter(name -> !foundNames.contains(name)).collect(Collectors.toList());

    if (!notFoundFleets.isEmpty()) {
      errors.add(
          "Invalid fleet names: "
              + String.join(", ", notFoundFleets)
              + " - not found in fleet table");
    }

    return new ArrayList<>(validFleetMap.keySet());
  }

  private List<Integer> validateConsistNumbers(
      List<String> consistNumbers,
      List<String> errors,
      Integer customerId,
      List<String> fleetNames) {
    if (CollectionUtils.isEmpty(consistNumbers)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validConsistMap =
        referenceDataRepository.getValidConsists(consistNumbers, customerId, fleetNames);

    List<String> foundNumbers = new ArrayList<>(validConsistMap.values());
    List<String> notFoundConsistNumbers =
        consistNumbers.stream()
            .filter(number -> !foundNumbers.contains(number))
            .collect(Collectors.toList());

    if (!notFoundConsistNumbers.isEmpty()) {
      String errorMessage;
      if (!CollectionUtils.isEmpty(fleetNames)) {
        errorMessage =
            "Invalid consist numbers: "
                + String.join(", ", notFoundConsistNumbers)
                + " - not found for the specified fleet(s): "
                + String.join(", ", fleetNames);
      } else {
        errorMessage =
            "Invalid consist numbers: "
                + String.join(", ", notFoundConsistNumbers)
                + " - not found for the customer";
      }
      errors.add(errorMessage);
    }

    return new ArrayList<>(validConsistMap.keySet());
  }

  private List<Integer> validateStocks(
      EventPatternTemplateRequestVM request,
      List<String> errors,
      Integer customerId,
      List<String> fleetNames) {

    List<StockType> stockTypes =
        referenceDataRepository.fetchStockTypesByFleetNames(fleetNames, customerId);

    List<EventPatternTemplateRequest.Stock> allStocks =
        getAllStocks(request, stockTypes, fleetNames, errors);

    if (CollectionUtils.isEmpty(allStocks)) {
      return new ArrayList<>();
    }

    Map<String, List<EventPatternTemplateRequest.Stock>> stocksByTypeName = new HashMap<>();

    for (EventPatternTemplateRequest.Stock stock : allStocks) {
      if (stock.getStockType() == null) {
        continue;
      }
      String stockTypeName = getStockTypeName(stock.getStockType(), stockTypes);
      stocksByTypeName.computeIfAbsent(stockTypeName, k -> new ArrayList<>()).add(stock);
    }

    List<Integer> allValidatedStockIds = new ArrayList<>();

    for (Map.Entry<String, List<EventPatternTemplateRequest.Stock>> entry :
        stocksByTypeName.entrySet()) {
      String stockTypeName = entry.getKey();
      List<EventPatternTemplateRequest.Stock> stocksOfType = entry.getValue();

      List<String> stockNumbers =
          stocksOfType.stream()
              .map(EventPatternTemplateRequest.Stock::getStockNumber)
              .collect(Collectors.toList());

      Map<Integer, String> validStockMap =
          referenceDataRepository.getValidStocks(
              stockNumbers, customerId, fleetNames, stockTypeName);

      List<String> foundNumbers = new ArrayList<>(validStockMap.values());
      List<String> notFoundStocks =
          stockNumbers.stream()
              .filter(number -> !foundNumbers.contains(number))
              .collect(Collectors.toList());

      if (!notFoundStocks.isEmpty()) {
        String errorMessage;
        if (!CollectionUtils.isEmpty(fleetNames)) {
          errorMessage =
              "Invalid "
                  + stockTypeName
                  + " numbers: "
                  + String.join(", ", notFoundStocks)
                  + " - not found for the specified fleet(s): "
                  + String.join(", ", fleetNames);
        } else {
          errorMessage =
              "Invalid "
                  + stockTypeName
                  + " numbers: "
                  + String.join(", ", notFoundStocks)
                  + " - not found for the customer";
        }
        errors.add(errorMessage);
        return new ArrayList<>();
      }

      allValidatedStockIds.addAll(validStockMap.keySet());
    }

    return allValidatedStockIds;
  }

  private List<Integer> validateStockGroups(
      List<String> stockGroups, List<String> errors, Integer customerId) {
    if (CollectionUtils.isEmpty(stockGroups)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validStockGroupMap =
        referenceDataRepository.getValidStockGroups(stockGroups, customerId);

    List<String> foundNames = new ArrayList<>(validStockGroupMap.values());
    List<String> notFoundStockGroups =
        stockGroups.stream()
            .filter(name -> !foundNames.contains(name))
            .collect(Collectors.toList());

    if (!notFoundStockGroups.isEmpty()) {
      errors.add(
          "Invalid stock groups: "
              + String.join(", ", notFoundStockGroups)
              + " - not found in stock_group table for customer's realm");
    }

    return new ArrayList<>(validStockGroupMap.keySet());
  }

  private List<Integer> validateCategories(
      List<String> categories, List<String> errors, Integer customerId) {
    if (CollectionUtils.isEmpty(categories)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validCategoryMap =
        referenceDataRepository.getValidCategories(categories, customerId);

    List<String> foundNames = new ArrayList<>(validCategoryMap.values());
    List<String> notFoundCategories =
        categories.stream().filter(name -> !foundNames.contains(name)).collect(Collectors.toList());

    if (!notFoundCategories.isEmpty()) {
      errors.add(
          "Invalid categories: "
              + String.join(", ", notFoundCategories)
              + " - not found in category table");
    }

    return new ArrayList<>(validCategoryMap.keySet());
  }

  private List<Integer> validatePriorities(
      List<String> priorityNames, List<String> errors, Integer customerId) {
    if (CollectionUtils.isEmpty(priorityNames)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validPriorityMap =
        referenceDataRepository.getValidPriorities(priorityNames, customerId);

    List<String> foundNames = new ArrayList<>(validPriorityMap.values());
    List<String> notFoundPriorities =
        priorityNames.stream()
            .filter(name -> !foundNames.contains(name))
            .collect(Collectors.toList());

    if (!notFoundPriorities.isEmpty()) {
      errors.add(
          "Invalid priorities: "
              + String.join(", ", notFoundPriorities)
              + " - not found in priority table");
    }
    return new ArrayList<>(validPriorityMap.keySet());
  }

  private List<Integer> validateEventTemplates(
      List<String> eventTemplateNames,
      List<String> errors,
      Integer customerId,
      List<String> fleetNames) {
    if (CollectionUtils.isEmpty(eventTemplateNames)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validEventTemplateMap =
        referenceDataRepository.getValidEventTemplates(eventTemplateNames, customerId, fleetNames);

    List<String> foundNames = new ArrayList<>(validEventTemplateMap.values());
    List<String> notFoundEventTemplates =
        eventTemplateNames.stream()
            .filter(name -> !foundNames.contains(name))
            .collect(Collectors.toList());

    if (!notFoundEventTemplates.isEmpty()) {
      String errorMessage;
      if (!CollectionUtils.isEmpty(fleetNames)) {
        errorMessage =
            "Invalid event templates: "
                + String.join(", ", notFoundEventTemplates)
                + " - not found for the specified fleet(s): "
                + String.join(", ", fleetNames);
      } else {
        errorMessage =
            "Invalid event templates: "
                + String.join(", ", notFoundEventTemplates)
                + " - not found for the customer";
      }
      errors.add(errorMessage);
    }

    return new ArrayList<>(validEventTemplateMap.keySet());
  }

  private List<Integer> validateLocations(
      List<String> locationNames, List<String> errors, Integer customerId) {
    if (CollectionUtils.isEmpty(locationNames)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validLocationMap =
        referenceDataRepository.getValidLocations(locationNames, customerId);

    List<String> foundNames = new ArrayList<>(validLocationMap.values());
    List<String> notFoundLocationNames =
        locationNames.stream()
            .filter(name -> !foundNames.contains(name))
            .collect(Collectors.toList());

    if (!notFoundLocationNames.isEmpty()) {
      errors.add("Invalid locations: " + notFoundLocationNames + " - not found in location table");
    }

    return new ArrayList<>(validLocationMap.keySet());
  }

  private List<Integer> validateMileposts(
      List<String> milepostNames, List<String> errors, Integer customerId) {
    if (CollectionUtils.isEmpty(milepostNames)) {
      return new ArrayList<>();
    }

    Map<Integer, String> validMilepostMap =
        referenceDataRepository.getValidMileposts(milepostNames, customerId);

    List<String> foundNames = new ArrayList<>(validMilepostMap.values());
    List<String> notFoundMilepostNames =
        milepostNames.stream()
            .filter(name -> !foundNames.contains(name))
            .collect(Collectors.toList());

    if (!notFoundMilepostNames.isEmpty()) {
      errors.add(
          "Invalid mileposts: "
              + notFoundMilepostNames
              + " - not found in poi table with type Milepost");
    }

    return new ArrayList<>(validMilepostMap.keySet());
  }

  private List<EventPatternTemplateRequest.Stock> getAllStocks(
      EventPatternTemplateRequestVM request,
      List<StockType> stockTypes,
      List<String> fleetNames,
      List<String> errors) {

    List<EventPatternTemplateRequest.Stock> allStocks = new ArrayList<>();

    // Add unit numbers
    if (request.getEventPatternUnitNumbers() != null
        && !request.getEventPatternUnitNumbers().isEmpty()) {
      allStocks.addAll(
          createStocksForType(
              request.getEventPatternUnitNumbers(),
              stockTypes,
              Constants.UNIT,
              fleetNames,
              errors));
    }

    // Add vehicle numbers
    if (request.getEventPatternVehicleNumbers() != null
        && !request.getEventPatternVehicleNumbers().isEmpty()) {
      allStocks.addAll(
          createStocksForType(
              request.getEventPatternVehicleNumbers(),
              stockTypes,
              Constants.VEHICLE,
              fleetNames,
              errors));
    }

    // Add loco numbers
    if (request.getEventPatternLocoNumbers() != null
        && !request.getEventPatternLocoNumbers().isEmpty()) {
      allStocks.addAll(
          createStocksForType(
              request.getEventPatternLocoNumbers(),
              stockTypes,
              Constants.LOCO,
              fleetNames,
              errors));
    }

    return allStocks;
  }

  /**
   * Create Stock objects for a given stock type. This method handles unit numbers, vehicle numbers,
   * and loco numbers uniformly. The stock numbers will be validated against the given fleet names,
   * or all fleets of the customer if no fleet is provided.
   *
   * @param stockNumbers List of stock numbers (unit/vehicle/loco numbers)
   * @param stockTypes List of allowed stock types for the fleets
   * @param stockTypeName Name of the stock type (unit/vehicle/loco)
   * @param fleetNames List of fleet names for context in error messages
   * @param errors List to collect validation errors
   * @return List of Stock objects with stock numbers and type IDs
   */
  private List<EventPatternTemplateRequest.Stock> createStocksForType(
      List<String> stockNumbers,
      List<StockType> stockTypes,
      String stockTypeName,
      List<String> fleetNames,
      List<String> errors) {

    StockType stockType = getAllowedStockType(stockTypes, stockTypeName);

    // If stock type is not allowed for the given fleets, it's a validation error
    if (stockType == null) {
      String errorMessage;
      if (!CollectionUtils.isEmpty(fleetNames)) {
        errorMessage =
            "Stock type '"
                + stockTypeName
                + "' is not allowed for the specified fleet(s): "
                + String.join(", ", fleetNames)
                + ". Cannot process "
                + stockTypeName
                + " numbers: "
                + String.join(", ", stockNumbers);
      } else {
        errorMessage =
            "Stock type '"
                + stockTypeName
                + "' is not found for the customer. Cannot process "
                + stockTypeName
                + " numbers: "
                + String.join(", ", stockNumbers);
      }
      errors.add(errorMessage);
      return new ArrayList<>(); // Return empty list, errors will be thrown later
    }

    return stockNumbers.stream()
        .map(
            stockNumber -> {
              EventPatternTemplateRequest.Stock stock = new EventPatternTemplateRequest.Stock();
              stock.setStockNumber(stockNumber);
              stock.setStockType(stockType.getId());
              return stock;
            })
        .collect(Collectors.toList());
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

  /**
   * Get the stock type name by ID from the list of stock types.
   *
   * @param stockTypeId ID of the stock type
   * @param stockTypes List of stock types
   * @return Stock type name or "stock" if not found
   */
  private String getStockTypeName(Integer stockTypeId, List<StockType> stockTypes) {
    if (stockTypes == null || stockTypeId == null) {
      return "stock";
    }
    for (StockType st : stockTypes) {
      if (st.getId().equals(stockTypeId)) {
        return st.getName().toLowerCase();
      }
    }
    return "stock";
  }
}
