package com.eventpatternstemplate.service.impl;

import com.eventpatternstemplate.exceptions.ResourceNotFoundException;
import com.eventpatternstemplate.model.GroupByResponse;
import com.eventpatternstemplate.repository.GroupByRepository;
import com.eventpatternstemplate.service.GroupByService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupByServiceImpl implements GroupByService {

  private final GroupByRepository groupByRepository;

  @Override
  @Transactional(readOnly = true)
  public List<GroupByResponse> getAllGroupByOptions(String realm) {
    return groupByRepository.findAllGroupByOptions(realm);
  }

  @Override
  @Transactional(readOnly = true)
  public GroupByResponse getGroupByByName(String realm, String name) {
    return groupByRepository
        .findGroupByByName(realm, name)
        .orElseThrow(
            () -> new ResourceNotFoundException("Group by option not found with name: " + name));
  }
}
