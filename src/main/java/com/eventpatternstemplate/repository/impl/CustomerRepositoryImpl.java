package com.eventpatternstemplate.repository.impl;

import static com.r3m.gen.postgres.jooq.tables.TableCustomer.CUSTOMER;

import com.eventpatternstemplate.repository.CustomerRepository;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@RequiredArgsConstructor
public class CustomerRepositoryImpl implements CustomerRepository {

  private final DSLContext dslContext;

  @Override
  public Optional<Integer> getCustomerId(@NonNull String realm) {
    return dslContext
        .select(CUSTOMER.ID)
        .from(CUSTOMER)
        .where(CUSTOMER.REALM.eq(realm))
        .fetchOptionalInto(Integer.class);
  }
}
