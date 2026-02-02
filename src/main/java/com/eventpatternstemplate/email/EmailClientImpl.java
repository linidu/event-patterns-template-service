package com.eventpatternstemplate.email;

import com.emailservice.client.EmailApi;
import com.emailservice.client.SendEmailRequestVM;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class EmailClientImpl implements EmailClient {
  private final EmailApi emailApi;

  @Override
  public void sendEmail(SendEmailRequestVM request) {
    emailApi.sendEmail(request);
  }
}
