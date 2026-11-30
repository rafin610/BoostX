package com.boostx.app.ui.screens.memory;

import com.boostx.app.data.source.AppIconLoader;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.MemoryCleanupGateway;
import com.boostx.app.domain.repository.MemoryRepository;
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
public final class KeepAppsViewModel_Factory implements Factory<KeepAppsViewModel> {
  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<MemoryCleanupGateway> cleanupGatewayProvider;

  private final Provider<AppIconLoader> appIconLoaderProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private KeepAppsViewModel_Factory(Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<MemoryCleanupGateway> cleanupGatewayProvider,
      Provider<AppIconLoader> appIconLoaderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.cleanupGatewayProvider = cleanupGatewayProvider;
    this.appIconLoaderProvider = appIconLoaderProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public KeepAppsViewModel get() {
    return newInstance(memoryRepositoryProvider.get(), cleanupGatewayProvider.get(), appIconLoaderProvider.get(), analyticsTrackerProvider.get());
  }

  public static KeepAppsViewModel_Factory create(
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<MemoryCleanupGateway> cleanupGatewayProvider,
      Provider<AppIconLoader> appIconLoaderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new KeepAppsViewModel_Factory(memoryRepositoryProvider, cleanupGatewayProvider, appIconLoaderProvider, analyticsTrackerProvider);
  }

  public static KeepAppsViewModel newInstance(MemoryRepository memoryRepository,
      MemoryCleanupGateway cleanupGateway, AppIconLoader appIconLoader,
      AnalyticsTracker analyticsTracker) {
    return new KeepAppsViewModel(memoryRepository, cleanupGateway, appIconLoader, analyticsTracker);
  }
}
