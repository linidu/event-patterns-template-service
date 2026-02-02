package com.eventpatternstemplate.service;

import com.eventpatternstemplate.model.GroupByResponse;
import java.util.List;

public interface GroupByService {

  /**
   * Get all available group by options.
   *
   * @param realm The realm
   * @return List of all group by options
   */
  List<GroupByResponse> getAllGroupByOptions(String realm);

  /**
   * Get a specific group by option by name.
   *
   * @param realm The realm
   * @param name The name of the group by option
   * @return The group by option
   */
  GroupByResponse getGroupByByName(String realm, String name);
}
