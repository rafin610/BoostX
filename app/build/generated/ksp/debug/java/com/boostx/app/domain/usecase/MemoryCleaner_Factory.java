package com.boostx.app.domain.usecase;

import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.MemoryCleanupGateway;
import com.boostx.app.domain.repository.MemoryRepository;
import com.boostx.app.domain.repository.ShizukuMemoryGateway;
import com.boostx.app.domain.repository.TimeProvider;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineDispatcher;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("com.boostx.app.data.di.DefaultDispatcher")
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
public final class MemoryCleaner_Factory implements Factory<MemoryCleaner> {
  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<MemoryCleanupGateway> cleanupGatewayProvider;

  private final Provider<ShizukuMemoryGateway> shizukuGatewayProvider;

  private final Provider<TimeProvider> timeProvider;

  private final Provider<CoroutineDispatcher> workerDispatcherProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private MemoryCleaner_Factory(Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<MemoryCleanupGateway> cleanupGatewayProvider,
      Provider<ShizukuMemoryGateway> shizukuGatewayProvider, Provider<TimeProvider> timeProvider,
      Provider<CoroutineDispatcher> workerDispatcherProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.cleanupGatewayProvider = cleanupGatewayProvider;
    this.shizukuGatewayProvider = shizukuGatewayProvider;
    this.timeProvider = timeProvider;
    this.workerDispatcherProvider = workerDispatcherProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public MemoryCleaner get() {
    return newInstance(memoryRepositoryProvider.get(), cleanupGatewayProvider.get(), shizukuGatewayProvider.get(), timeProvider.get(), workerDispatcherProvider.get(), analyticsTrackerProvider.get());
  }

  public static MemoryCleaner_Factory create(Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<MemoryCleanupGateway> cleanupGatewayProvider,
      Provider<ShizukuMemoryGateway> shizukuGatewayProvider, Provider<TimeProvider> timeProvider,
      Provider<CoroutineDispatcher> workerDispatcherProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new MemoryCleaner_Factory(memoryRepositoryProvider, cleanupGatewayProvider, shizukuGatewayProvider, timeProvider, workerDispatcherProvider, analyticsTrackerProvider);
  }

  public static MemoryCleaner newInstance(MemoryRepository memoryRepository,
      MemoryCleanupGateway cleanupGateway, ShizukuMemoryGateway shizukuGateway,
      TimeProvider timeProvider, CoroutineDispatcher workerDispatcher,
      AnalyticsTracker analyticsTracker) {
    return new MemoryCleaner(memoryRepository, cleanupGateway, shizukuGateway, timeProvider, workerDispatcher, analyticsTracker);
  }
}
