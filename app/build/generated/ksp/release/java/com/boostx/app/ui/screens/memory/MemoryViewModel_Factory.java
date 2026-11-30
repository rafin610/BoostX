package com.boostx.app.ui.screens.memory;

import com.boostx.app.data.source.AppIconLoader;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import com.boostx.app.domain.repository.MemoryRepository;
import com.boostx.app.domain.repository.ProfileRepository;
import com.boostx.app.domain.repository.ShizukuMemoryGateway;
import com.boostx.app.domain.repository.UsageAccessChecker;
import com.boostx.app.domain.usecase.MemoryCleaner;
import com.boostx.app.service.ActiveSessionHolder;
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
public final class MemoryViewModel_Factory implements Factory<MemoryViewModel> {
  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<MemoryCleaner> memoryCleanerProvider;

  private final Provider<ShizukuMemoryGateway> shizukuGatewayProvider;

  private final Provider<UsageAccessChecker> usageAccessCheckerProvider;

  private final Provider<AppIconLoader> appIconLoaderProvider;

  private final Provider<ActiveSessionHolder> activeSessionHolderProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private MemoryViewModel_Factory(Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<MemoryCleaner> memoryCleanerProvider,
      Provider<ShizukuMemoryGateway> shizukuGatewayProvider,
      Provider<UsageAccessChecker> usageAccessCheckerProvider,
      Provider<AppIconLoader> appIconLoaderProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.memoryCleanerProvider = memoryCleanerProvider;
    this.shizukuGatewayProvider = shizukuGatewayProvider;
    this.usageAccessCheckerProvider = usageAccessCheckerProvider;
    this.appIconLoaderProvider = appIconLoaderProvider;
    this.activeSessionHolderProvider = activeSessionHolderProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public MemoryViewModel get() {
    return newInstance(memoryRepositoryProvider.get(), profileRepositoryProvider.get(), appPreferencesRepositoryProvider.get(), memoryCleanerProvider.get(), shizukuGatewayProvider.get(), usageAccessCheckerProvider.get(), appIconLoaderProvider.get(), activeSessionHolderProvider.get(), analyticsTrackerProvider.get());
  }

  public static MemoryViewModel_Factory create(Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<MemoryCleaner> memoryCleanerProvider,
      Provider<ShizukuMemoryGateway> shizukuGatewayProvider,
      Provider<UsageAccessChecker> usageAccessCheckerProvider,
      Provider<AppIconLoader> appIconLoaderProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new MemoryViewModel_Factory(memoryRepositoryProvider, profileRepositoryProvider, appPreferencesRepositoryProvider, memoryCleanerProvider, shizukuGatewayProvider, usageAccessCheckerProvider, appIconLoaderProvider, activeSessionHolderProvider, analyticsTrackerProvider);
  }

  public static MemoryViewModel newInstance(MemoryRepository memoryRepository,
      ProfileRepository profileRepository, AppPreferencesRepository appPreferencesRepository,
      MemoryCleaner memoryCleaner, ShizukuMemoryGateway shizukuGateway,
      UsageAccessChecker usageAccessChecker, AppIconLoader appIconLoader,
      ActiveSessionHolder activeSessionHolder, AnalyticsTracker analyticsTracker) {
    return new MemoryViewModel(memoryRepository, profileRepository, appPreferencesRepository, memoryCleaner, shizukuGateway, usageAccessChecker, appIconLoader, activeSessionHolder, analyticsTracker);
  }
}
