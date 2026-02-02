package com.eventpatternstemplate.email.processor;

import static com.eventpatternstemplate.Constants.KEY_AGGREGATION_KEY;
import static com.eventpatternstemplate.Constants.KEY_DATE_TIME;
import static com.eventpatternstemplate.Constants.KEY_EVENT_COUNT;
import static com.eventpatternstemplate.Constants.KEY_EVENT_PATTERN_TITLE;
import static com.eventpatternstemplate.Constants.KEY_GROUP_CRITERIA;
import static com.eventpatternstemplate.Constants.PH_AGGREGATION_KEY;
import static com.eventpatternstemplate.Constants.PH_DATE_TIME;
import static com.eventpatternstemplate.Constants.PH_EVENT_COUNT;
import static com.eventpatternstemplate.Constants.PH_EVENT_PATTERN_TITLE;
import static com.eventpatternstemplate.Constants.PH_GROUP_CRITERIA;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.eventpatternstemplate.email.model.Placeholders;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailEntityProcessorImpl implements EmailEntityProcessor {

  private static final TreeMap<String, String> PLACEHOLDER_MAPPING = new TreeMap<>();
  private final ObjectMapper objectMapper;

  static {
    PLACEHOLDER_MAPPING.put(KEY_EVENT_PATTERN_TITLE, PH_EVENT_PATTERN_TITLE);
    PLACEHOLDER_MAPPING.put(KEY_GROUP_CRITERIA, PH_GROUP_CRITERIA);
    PLACEHOLDER_MAPPING.put(KEY_EVENT_COUNT, PH_EVENT_COUNT);
    PLACEHOLDER_MAPPING.put(KEY_DATE_TIME, PH_DATE_TIME);
    PLACEHOLDER_MAPPING.put(KEY_AGGREGATION_KEY, PH_AGGREGATION_KEY);
  }

  @Override
  public String injectPlaceholders(String text, Placeholders placeholders) {
    Map<String, String> placeholderMap =
        objectMapper.convertValue(placeholders, new TypeReference<>() {});

    List<String> placeholderKeys = new ArrayList<>();
    List<String> placeholderValues = new ArrayList<>();

    addPlaceholderKeysAndValues(placeholderMap, placeholderKeys, placeholderValues);

    String[] keys = placeholderKeys.toArray(new String[0]);
    String[] values = placeholderValues.toArray(new String[0]);

    return StringUtils.replaceEach(text, keys, values);
  }

  private void addPlaceholderKeysAndValues(
      Map<String, String> placeholderMap,
      List<String> placeholderKeys,
      List<String> placeholderValues) {
    PLACEHOLDER_MAPPING.forEach(
        (key, value) -> {
          placeholderKeys.add(value);
          String placeholderValue =
              placeholderMap.get(key) == null || placeholderMap.get(key).isBlank()
                  ? ""
                  : placeholderMap.get(key);
          placeholderValues.add(placeholderValue);
        });
  }
}
