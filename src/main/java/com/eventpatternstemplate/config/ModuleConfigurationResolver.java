package com.eventpatternstemplate.config;

import com.core.typesafe.ModuleConfiguration;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModuleConfigurationResolver {

  @Bean
  public ModuleConfiguration getModuleConfiguration() {
    return new ModuleConfiguration(getApplicationConfigurations());
  }

  private Config getApplicationConfigurations() {
    return ConfigFactory.load().withFallback(ConfigFactory.load("config/queries"));
  }
}
