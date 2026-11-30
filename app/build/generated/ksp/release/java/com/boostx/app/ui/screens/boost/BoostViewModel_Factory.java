package com.boostx.app.ui.screens.boost;

import android.content.Context;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.InstalledAppsRepository;
import com.boostx.app.domain.repository.ProfileRepository;
import com.boostx.app.domain.usecase.PrepareBoostSessionUseCase;
import com.boostx.app.domain.usecase.RestoreSystemSettingsUseCase;
import com.boostx.app.service.ActiveSessionHolder;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BoostViewModel_Factory implements Factory<BoostViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<InstalledAppsRepository> installedAppsRepositoryProvider;

  private final Provider<PrepareBoostSessionUseCase> prepareBoostSessionUseCaseProvider;

  private final Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider;

  private final Provider<ActiveSessionHolder> activeSessionHolderProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private BoostViewModel_Factory(Provider<Context> contextProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<PrepareBoostSessionUseCase> prepareBoostSessionUseCaseProvider,
      Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.contextProvider = contextProvider;
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.installedAppsRepositoryProvider = installedAppsRepositoryProvider;
    this.prepareBoostSessionUseCaseProvider = prepareBoostSessionUseCaseProvider;
    this.restoreSystemSettingsUseCaseProvider = restoreSystemSettingsUseCaseProvider;
    this.activeSessionHolderProvider = activeSessionHolderProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public BoostViewModel get() {
    return newInstance(contextProvider.get(), profileRepositoryProvider.get(), installedAppsRepositoryProvider.get(), prepareBoostSessionUseCaseProvider.get(), restoreSystemSettingsUseCaseProvider.get(), activeSessionHolderProvider.get(), analyticsTrackerProvider.get());
  }

  public static BoostViewModel_Factory create(Provider<Context> contextProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<PrepareBoostSessionUseCase> prepareBoostSessionUseCaseProvider,
      Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new BoostViewModel_Factory(contextProvider, profileRepositoryProvider, installedAppsRepositoryProvider, prepareBoostSessionUseCaseProvider, restoreSystemSettingsUseCaseProvider, activeSessionHolderProvider, analyticsTrackerProvider);
  }

  public static BoostViewModel newInstance(Context context, ProfileRepository profileRepository,
      InstalledAppsRepository installedAppsRepository,
      PrepareBoostSessionUseCase prepareBoostSessionUseCase,
      RestoreSystemSettingsUseCase restoreSystemSettingsUseCase,
      ActiveSessionHolder activeSessionHolder, AnalyticsTracker analyticsTracker) {
    return new BoostViewModel(context, profileRepository, installedAppsRepository, prepareBoostSessionUseCase, restoreSystemSettingsUseCase, activeSessionHolder, analyticsTracker);
  }
}
