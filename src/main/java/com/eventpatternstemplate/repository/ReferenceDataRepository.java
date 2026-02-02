package com.eventpatternstemplate.repository;

import com.eventpatternstemplate.model.StockType;
import java.util.List;
import java.util.Map;

public interface ReferenceDataRepository {

  boolean existsGroupBy(String groupBy);

  Map<Integer, String> getValidFleets(List<String> fleetNames, Integer customerId);

  Map<Integer, String> getValidConsists(
      List<String> consistNumbers, Integer customerId, List<String> fleetNames);

  Map<Integer, String> getValidStocks(
      List<String> stockNumbers, Integer customerId, List<String> fleetNames, String stockTypeName);

  Map<Integer, String> getValidStockGroups(List<String> stockGroupNames, Integer customerId);

  Map<Integer, String> getValidCategories(List<String> categoryNames, Integer customerId);

  Map<Integer, String> getValidPriorities(List<String> priorityNames, Integer customerId);

  Map<Integer, String> getValidEventTemplates(
      List<String> eventTemplateNames, Integer customerId, List<String> fleetNames);

  boolean existsEmailTemplate(Long emailTemplateId, Integer customerId);

  Map<Integer, String> getValidLocations(List<String> locationNames, Integer customerId);

  Map<Integer, String> getValidMileposts(List<String> milepostNames, Integer customerId);

  List<StockType> fetchStockTypesByFleetNames(List<String> fleetNames, Integer customerId);

  boolean existsTitle(String title, Integer customerId);

  boolean existsTitle(String title, Integer customerId, Long excludeTemplateId);
}
