package com.eventpatternstemplate.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.eventpatternstemplate.exceptions.ResourceNotFoundException;
import com.eventpatternstemplate.model.GroupByResponse;
import com.eventpatternstemplate.repository.GroupByRepository;
import com.eventpatternstemplate.service.impl.GroupByServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GroupByServiceTest {

  @Mock private GroupByRepository groupByRepository;

  @InjectMocks private GroupByServiceImpl groupByService;

  @Test
  void testGetAllGroupByOptions() {
    String realm = "testRealm";
    List<GroupByResponse> mockList = List.of(new GroupByResponse());
    when(groupByRepository.findAllGroupByOptions(realm)).thenReturn(mockList);

    List<GroupByResponse> result = groupByService.getAllGroupByOptions(realm);

    assertEquals(mockList, result);
    verify(groupByRepository).findAllGroupByOptions(realm);
  }

  @Test
  void testGetGroupByByName_Found() {
    String realm = "testRealm";
    String name = "option1";
    GroupByResponse response = new GroupByResponse();
    when(groupByRepository.findGroupByByName(realm, name)).thenReturn(Optional.of(response));

    GroupByResponse result = groupByService.getGroupByByName(realm, name);

    assertEquals(response, result);
    verify(groupByRepository).findGroupByByName(realm, name);
  }

  @Test
  void testGetGroupByByName_NotFound() {
    String realm = "testRealm";
    String name = "missingOption";
    when(groupByRepository.findGroupByByName(realm, name)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> groupByService.getGroupByByName(realm, name));
    verify(groupByRepository).findGroupByByName(realm, name);
  }
}
