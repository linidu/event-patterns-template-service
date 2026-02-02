package com.eventpatternstemplate.service;

import java.util.Optional;
import lombok.NonNull;

public interface CustomerService {

  Optional<Integer> getCustomerId(@NonNull String realm);
}
