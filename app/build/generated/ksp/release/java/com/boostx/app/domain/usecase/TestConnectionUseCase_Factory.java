package com.boostx.app.domain.usecase;

import com.boostx.app.domain.repository.DeviceTelemetryRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class TestConnectionUseCase_Factory implements Factory<TestConnectionUseCase> {
  private final Provider<DeviceTelemetryRepository> telemetryRepositoryProvider;

  private TestConnectionUseCase_Factory(
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider) {
    this.telemetryRepositoryProvider = telemetryRepositoryProvider;
  }

  @Override
  public TestConnectionUseCase get() {
    return newInstance(telemetryRepositoryProvider.get());
  }

  public static TestConnectionUseCase_Factory create(
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider) {
    return new TestConnectionUseCase_Factory(telemetryRepositoryProvider);
  }

  public static TestConnectionUseCase newInstance(DeviceTelemetryRepository telemetryRepository) {
    return new TestConnectionUseCase(telemetryRepository);
  }
}
