package com.eventpatternstemplate.repository;

import com.eventpatternstemplate.model.GroupByResponse;
import java.util.List;
import java.util.Optional;

public interface GroupByRepository {

  List<GroupByResponse> findAllGroupByOptions(String realm);

  Optional<GroupByResponse> findGroupByByName(String realm, String name);
}
