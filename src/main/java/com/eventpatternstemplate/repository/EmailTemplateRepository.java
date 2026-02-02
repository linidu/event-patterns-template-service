package com.eventpatternstemplate.repository;

import com.eventpatternstemplate.email.model.EmailTemplateRecord;
import java.util.Optional;
import lombok.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailTemplateRepository {

  Optional<EmailTemplateRecord> getEmailTemplateById(
      @NonNull String realm, @NonNull Long emailTemplateId);
}
