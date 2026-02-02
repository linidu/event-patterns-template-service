package com.eventpatternstemplate.repository.impl;

import static com.eventpatternstemplate.config.constants.Constants.GET_ALL_GROUP_BY_OPTIONS_QUERY;
import static com.eventpatternstemplate.config.constants.Constants.GET_GROUP_BY_BY_NAME_QUERY;

import com.core.typesafe.ModuleConfiguration;
import com.eventpatternstemplate.config.constants.ColumnNames;
import com.eventpatternstemplate.exceptions.EventPatternTemplateException;
import com.eventpatternstemplate.model.GroupByResponse;
import com.eventpatternstemplate.repository.GroupByRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GroupByRepositoryImpl implements GroupByRepository {

  private final ModuleConfiguration mc;
  private final DSLContext dslContext;

  @Override
  public List<GroupByResponse> findAllGroupByOptions(String realm) {
    try {
      String query = mc.getQuery(GET_ALL_GROUP_BY_OPTIONS_QUERY);

      return dslContext
          .resultQuery(query)
          .fetch()
          .map(
              record ->
                  GroupByResponse.builder()
                      .id(record.get(ColumnNames.ID, Integer.class))
                      .name(record.get(ColumnNames.NAME, String.class))
                      .build());

    } catch (Exception e) {
      String message = "Error while fetching group by options: " + e.getMessage();
      log.error(message, e);
      throw new EventPatternTemplateException(message, e);
    }
  }

  @Override
  public Optional<GroupByResponse> findGroupByByName(String realm, String name) {
    try {
      String query = mc.getQuery(GET_GROUP_BY_BY_NAME_QUERY);

      return dslContext
          .resultQuery(query, name)
          .fetchOptional()
          .map(
              record ->
                  GroupByResponse.builder()
                      .id(record.get(ColumnNames.ID, Integer.class))
                      .name(record.get(ColumnNames.NAME, String.class))
                      .build());

    } catch (Exception e) {
      String message =
          String.format("Error while finding group by with name '%s': %s", name, e.getMessage());
      log.error(message, e);
      throw new EventPatternTemplateException(message, e);
    }
  }
}
