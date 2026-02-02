package com.eventpatternstemplate.model;

import java.util.List;
import lombok.Value;
import org.springframework.data.domain.Page;

@Value
public class PaginatedResponse<T> {
  List<T> content;
  int page;
  int size;
  long totalElements;
  int totalPages;
  boolean first;
  boolean last;

  public static <T> PaginatedResponse<T> of(Page<T> page) {
    return new PaginatedResponse<>(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.isFirst(),
        page.isLast());
  }
}
