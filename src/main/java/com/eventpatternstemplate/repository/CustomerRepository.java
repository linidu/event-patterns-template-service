package com.eventpatternstemplate.repository;

import java.util.Optional;
import lombok.NonNull;

public interface CustomerRepository {

  Optional<Integer> getCustomerId(@NonNull String realm);
}
