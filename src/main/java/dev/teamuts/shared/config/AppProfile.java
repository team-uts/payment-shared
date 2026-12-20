package dev.teamuts.shared.config;

import java.util.Arrays;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;

public class AppProfile implements EnvironmentAware {
  private String[] profiles;

  public static final String LOCAL = "local";
  public static final String ALPHA = "alpha";
  public static final String BATCH = "batch";

  @Override
  public void setEnvironment(Environment environment) {
    var activeProfiles = environment.getActiveProfiles();
    var defaultProfiles = environment.getDefaultProfiles();

    this.profiles = activeProfiles.length > 0 ? activeProfiles : defaultProfiles;
  }

  public boolean isLocal() {
    return hasProfile(LOCAL);
  }

  public boolean isAlpha() {
    return hasProfile(ALPHA);
  }

  public boolean isBatch() {
    return hasProfile(BATCH);
  }

  private boolean hasProfile(String profile) {
    return Arrays.asList(profiles).contains(profile);
  }
}
