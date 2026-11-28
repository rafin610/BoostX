package com.boostx.app.domain.usecase;

import com.boostx.app.domain.repository.AppPreferencesRepository;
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
public final class PrepareBoostSessionUseCase_Factory implements Factory<PrepareBoostSessionUseCase> {
  private final Provider<SystemSettingsController> systemSettingsControllerProvider;

  private final Provider<MemoryCleaner> memoryCleanerProvider;

  private final Provider<AppPreferencesRepository> preferencesRepositoryProvider;

  private PrepareBoostSessionUseCase_Factory(
      Provider<SystemSettingsController> systemSettingsControllerProvider,
      Provider<MemoryCleaner> memoryCleanerProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider) {
    this.systemSettingsControllerProvider = systemSettingsControllerProvider;
    this.memoryCleanerProvider = memoryCleanerProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  @Override
  public PrepareBoostSessionUseCase get() {
    return newInstance(systemSettingsControllerProvider.get(), memoryCleanerProvider.get(), preferencesRepositoryProvider.get());
  }

  public static PrepareBoostSessionUseCase_Factory create(
      Provider<SystemSettingsController> systemSettingsControllerProvider,
      Provider<MemoryCleaner> memoryCleanerProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider) {
    return new PrepareBoostSessionUseCase_Factory(systemSettingsControllerProvider, memoryCleanerProvider, preferencesRepositoryProvider);
  }

  public static PrepareBoostSessionUseCase newInstance(
      SystemSettingsController systemSettingsController, MemoryCleaner memoryCleaner,
      AppPreferencesRepository preferencesRepository) {
    return new PrepareBoostSessionUseCase(systemSettingsController, memoryCleaner, preferencesRepository);
  }
}
