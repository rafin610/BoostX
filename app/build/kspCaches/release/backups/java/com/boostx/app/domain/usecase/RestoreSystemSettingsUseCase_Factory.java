package com.boostx.app.domain.usecase;

import com.boostx.app.domain.repository.SystemSettingsController;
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
public final class RestoreSystemSettingsUseCase_Factory implements Factory<RestoreSystemSettingsUseCase> {
  private final Provider<SystemSettingsController> systemSettingsControllerProvider;

  private RestoreSystemSettingsUseCase_Factory(
      Provider<SystemSettingsController> systemSettingsControllerProvider) {
    this.systemSettingsControllerProvider = systemSettingsControllerProvider;
  }

  @Override
  public RestoreSystemSettingsUseCase get() {
    return newInstance(systemSettingsControllerProvider.get());
  }

  public static RestoreSystemSettingsUseCase_Factory create(
      Provider<SystemSettingsController> systemSettingsControllerProvider) {
    return new RestoreSystemSettingsUseCase_Factory(systemSettingsControllerProvider);
  }

  public static RestoreSystemSettingsUseCase newInstance(
      SystemSettingsController systemSettingsController) {
    return new RestoreSystemSettingsUseCase(systemSettingsController);
  }
}
