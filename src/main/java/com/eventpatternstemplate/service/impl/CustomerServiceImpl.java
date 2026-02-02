package com.eventpatternstemplate.service.impl;

import com.eventpatternstemplate.repository.CustomerRepository;
import com.eventpatternstemplate.service.CustomerService;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

  private final CustomerRepository repository;

  @Override
  public Optional<Integer> getCustomerId(@NonNull String realm) {
    return repository.getCustomerId(realm);
  }
}
