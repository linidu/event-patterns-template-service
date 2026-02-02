package com.eventpatternstemplate.endpoint;

import com.eventpatternstemplate.model.GroupByResponse;
import com.eventpatternstemplate.service.GroupByService;
import com.openapi.api.GroupByApi;
import com.openapi.model.GroupByVM;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class GroupByEndpoint implements GroupByApi {

  private final GroupByService groupByService;

  @Override
  public ResponseEntity<List<GroupByVM>> getGroupByOptions(String realm, String name) {
    List<GroupByResponse> responses;
    if (name == null || name.isBlank()) {
      responses = groupByService.getAllGroupByOptions(realm);
    } else {
      responses = Collections.singletonList(groupByService.getGroupByByName(realm, name));
    }

    List<GroupByVM> result =
        responses.stream().map(this::mapToGroupByResponse).collect(Collectors.toList());

    return ResponseEntity.ok(result);
  }

  private GroupByVM mapToGroupByResponse(GroupByResponse response) {
    GroupByVM groupBy = new GroupByVM();
    groupBy.setId(response.getId());
    groupBy.setName(response.getName());
    return groupBy;
  }
}
