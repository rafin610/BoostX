package com.boostx.app;

import com.boostx.app.data.source.AppIconSource;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import com.boostx.app.domain.repository.MemoryRepository;
import com.boostx.app.domain.repository.ProfileRepository;
import com.boostx.app.domain.usecase.RestoreSystemSettingsUseCase;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class BoostXApp_MembersInjector implements MembersInjector<BoostXApp> {
  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider;

  private final Provider<AppIconSource> appIconSourceProvider;

  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private BoostXApp_MembersInjector(Provider<ProfileRepository> profileRepositoryProvider,
      Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider,
      Provider<AppIconSource> appIconSourceProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.restoreSystemSettingsUseCaseProvider = restoreSystemSettingsUseCaseProvider;
    this.appIconSourceProvider = appIconSourceProvider;
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public void injectMembers(BoostXApp instance) {
    injectProfileRepository(instance, profileRepositoryProvider.get());
    injectRestoreSystemSettingsUseCase(instance, restoreSystemSettingsUseCaseProvider.get());
    injectAppIconSource(instance, appIconSourceProvider.get());
    injectMemoryRepository(instance, memoryRepositoryProvider.get());
    injectAppPreferencesRepository(instance, appPreferencesRepositoryProvider.get());
    injectAnalyticsTracker(instance, analyticsTrackerProvider.get());
  }

  public static MembersInjector<BoostXApp> create(
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider,
      Provider<AppIconSource> appIconSourceProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new BoostXApp_MembersInjector(profileRepositoryProvider, restoreSystemSettingsUseCaseProvider, appIconSourceProvider, memoryRepositoryProvider, appPreferencesRepositoryProvider, analyticsTrackerProvider);
  }

  @InjectedFieldSignature("com.boostx.app.BoostXApp.profileRepository")
  public static void injectProfileRepository(BoostXApp instance,
      ProfileRepository profileRepository) {
    instance.profileRepository = profileRepository;
  }

  @InjectedFieldSignature("com.boostx.app.BoostXApp.restoreSystemSettingsUseCase")
  public static void injectRestoreSystemSettingsUseCase(BoostXApp instance,
      RestoreSystemSettingsUseCase restoreSystemSettingsUseCase) {
    instance.restoreSystemSettingsUseCase = restoreSystemSettingsUseCase;
  }

  @InjectedFieldSignature("com.boostx.app.BoostXApp.appIconSource")
  public static void injectAppIconSource(BoostXApp instance, AppIconSource appIconSource) {
    instance.appIconSource = appIconSource;
  }

  @InjectedFieldSignature("com.boostx.app.BoostXApp.memoryRepository")
  public static void injectMemoryRepository(BoostXApp instance, MemoryRepository memoryRepository) {
    instance.memoryRepository = memoryRepository;
  }

  @InjectedFieldSignature("com.boostx.app.BoostXApp.appPreferencesRepository")
  public static void injectAppPreferencesRepository(BoostXApp instance,
      AppPreferencesRepository appPreferencesRepository) {
    instance.appPreferencesRepository = appPreferencesRepository;
  }

  @InjectedFieldSignature("com.boostx.app.BoostXApp.analyticsTracker")
  public static void injectAnalyticsTracker(BoostXApp instance, AnalyticsTracker analyticsTracker) {
    instance.analyticsTracker = analyticsTracker;
  }
}
