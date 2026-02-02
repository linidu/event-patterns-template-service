package com.eventpatternstemplate.repository.impl;

import static com.r3m.gen.postgres.jooq.tables.TableCustomer.CUSTOMER;
import static com.r3m.gen.postgres.jooq.tables.TableEmailTemplate.EMAIL_TEMPLATE;
import static com.eventpatternstemplate.config.constants.Constants.EMAIL_TEMPLATE_TYPE;

import com.eventpatternstemplate.email.model.EmailTemplateRecord;
import com.eventpatternstemplate.repository.EmailTemplateRepository;
import java.util.Optional;
import lombok.NonNull;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class EmailTemplateRepositoryImpl implements EmailTemplateRepository {

  private final DSLContext dslContext;

  public EmailTemplateRepositoryImpl(DSLContext dslContext) {
    this.dslContext = dslContext;
  }

  @Override
  public Optional<EmailTemplateRecord> getEmailTemplateById(
      @NonNull String realm, @NonNull Long emailTemplateId) {
    return dslContext
        .select(
            EMAIL_TEMPLATE.ID,
            EMAIL_TEMPLATE.TEMPLATE_NAME,
            EMAIL_TEMPLATE.SUBJECT,
            EMAIL_TEMPLATE.BODY,
            EMAIL_TEMPLATE.RECIPIENTS,
            EMAIL_TEMPLATE.CC,
            EMAIL_TEMPLATE.TYPE,
            EMAIL_TEMPLATE.APPLICABILITY)
        .from(EMAIL_TEMPLATE)
        .join(CUSTOMER)
        .on(EMAIL_TEMPLATE.CUSTOMER_ID.eq(CUSTOMER.ID))
        .where(
            EMAIL_TEMPLATE
                .ID
                .eq(emailTemplateId.intValue())
                .and(CUSTOMER.REALM.eq(realm))
                .and(EMAIL_TEMPLATE.APPLICABILITY.eq(EMAIL_TEMPLATE_TYPE)))
        .fetchOptional(r -> r.into(EmailTemplateRecord.class));
  }
}
