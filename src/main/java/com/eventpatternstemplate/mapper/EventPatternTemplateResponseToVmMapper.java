package com.eventpatternstemplate.mapper;

import com.eventpatternstemplate.config.constants.Constants;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import com.eventpatternstemplate.repository.helper.EventPatternTemplateReadHelper;
import com.openapi.model.EventPatternTemplateResponseVM;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EventPatternTemplateResponseToVmMapper {

  private static final Logger log =
      LoggerFactory.getLogger(EventPatternTemplateResponseToVmMapper.class);
  private final EventPatternTemplateReadHelper readHelperHelper;

  @Autowired
  public EventPatternTemplateResponseToVmMapper(EventPatternTemplateReadHelper readHelperHelper) {
    this.readHelperHelper = readHelperHelper;
  }

  public EventPatternTemplateResponseVM toResponseVM(EventPatternTemplateResponse response) {
    if (response == null) {
      return null;
    }

    EventPatternTemplateResponseVM responseVM = new EventPatternTemplateResponseVM();

    responseVM.setId(response.getId());
    responseVM.setTitle(response.getTitle());
    responseVM.setRationale(response.getRationale());
    responseVM.setGroupBy(response.getGroupBy());
    responseVM.setThreshold(response.getThreshold());
    responseVM.setDuration(response.getDuration());
    responseVM.setEmailTemplateId(response.getEmailTemplateId());
    responseVM.setEmailTemplateName(response.getEmailTemplateName());
    responseVM.setPublished(response.getPublished());
    responseVM.setCreatedTime(response.getCreatedTime());
    responseVM.setLastUpdatedTime(response.getLastUpdatedTime());

    // Map collections with null checks and proper VM conversion
    if (response.getEventPatternFleets() != null) {
      responseVM.setEventPatternFleets(
          response.getEventPatternFleets().stream()
              .map(EventPatternTemplateResponse.Fleet::getFleetName)
              .collect(Collectors.toList()));
    }

    if (response.getEventPatternConsistNumbers() != null) {
      responseVM.setEventPatternConsistNumbers(
          response.getEventPatternConsistNumbers().stream()
              .map(EventPatternTemplateResponse.ConsistNumber::getConsistNumber)
              .collect(Collectors.toList()));
    }

    // Handle stocks - first check the main stocks collection and categorize them
    if (response.getEventPatternStocks() != null) {
      List<String> units = new ArrayList<>();
      List<String> vehicles = new ArrayList<>();
      List<String> locos = new ArrayList<>();

      // Categorize each stock based on its type name
      response
          .getEventPatternStocks()
          .forEach(
              stock -> {
                String stockTypeName =
                    stock.getStockType() != null ? stock.getStockType().toLowerCase() : "";
                String stockNumber = stock.getStockNumber();

                if (stockNumber != null) {
                  switch (stockTypeName) {
                    case Constants.UNIT:
                      units.add(stockNumber);
                      break;
                    case Constants.VEHICLE:
                      vehicles.add(stockNumber);
                      break;
                    case Constants.LOCO:
                      locos.add(stockNumber);
                      break;
                    default:
                      log.warn("Unknown stock type: {} for stock: {}", stockTypeName, stockNumber);
                      break;
                  }
                }
              });

      // Set the categorized collections
      responseVM.setEventPatternUnitNumbers(units);
      responseVM.setEventPatternVehicleNumbers(vehicles);
      responseVM.setEventPatternLocoNumbers(locos);
    }

    if (response.getEventPatternStockGroups() != null) {
      responseVM.setEventPatternStockGroups(
          response.getEventPatternStockGroups().stream()
              .map(EventPatternTemplateResponse.StockGroup::getStockGroup)
              .collect(Collectors.toList()));
    }

    if (response.getEventPatternCategories() != null) {
      responseVM.setEventPatternCategories(
          response.getEventPatternCategories().stream()
              .map(EventPatternTemplateResponse.Category::getCategory)
              .collect(Collectors.toList()));
    }

    if (response.getEventPatternPriorities() != null) {
      responseVM.setEventPatternPriorities(
          response.getEventPatternPriorities().stream()
              .map(EventPatternTemplateResponse.Priority::getPriority)
              .collect(Collectors.toList()));
    }

    if (response.getEventPatternEventTemplates() != null) {
      responseVM.setEventPatternEventTemplates(
          response.getEventPatternEventTemplates().stream()
              .map(EventPatternTemplateResponse.EventTemplate::getTemplateName)
              .collect(Collectors.toList()));
    }

    if (response.getEventPatternLocations() != null) {
      responseVM.setEventPatternLocations(
          response.getEventPatternLocations().stream()
              .map(EventPatternTemplateResponse.Location::getLocationName)
              .collect(Collectors.toList()));
    }

    if (response.getEventPatternMileposts() != null) {
      responseVM.setEventPatternMileposts(
          response.getEventPatternMileposts().stream()
              .map(EventPatternTemplateResponse.Milepost::getMilepostName)
              .collect(Collectors.toList()));
    }

    return responseVM;
  }
}
