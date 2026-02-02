package com.eventpatternstemplate.email.processor;

import com.eventpatternstemplate.email.model.Placeholders;

public interface EmailEntityProcessor {

  String injectPlaceholders(String text, Placeholders placeholders);
}
