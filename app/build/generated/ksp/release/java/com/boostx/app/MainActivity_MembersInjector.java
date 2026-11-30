package com.boostx.app;

import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.AppPreferencesRepository;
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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private MainActivity_MembersInjector(Provider<AnalyticsTracker> analyticsTrackerProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider) {
    this.analyticsTrackerProvider = analyticsTrackerProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectAnalyticsTracker(instance, analyticsTrackerProvider.get());
    injectAppPreferencesRepository(instance, appPreferencesRepositoryProvider.get());
  }

  public static MembersInjector<MainActivity> create(
      Provider<AnalyticsTracker> analyticsTrackerProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider) {
    return new MainActivity_MembersInjector(analyticsTrackerProvider, appPreferencesRepositoryProvider);
  }

  @InjectedFieldSignature("com.boostx.app.MainActivity.analyticsTracker")
  public static void injectAnalyticsTracker(MainActivity instance,
      AnalyticsTracker analyticsTracker) {
    instance.analyticsTracker = analyticsTracker;
  }

  @InjectedFieldSignature("com.boostx.app.MainActivity.appPreferencesRepository")
  public static void injectAppPreferencesRepository(MainActivity instance,
      AppPreferencesRepository appPreferencesRepository) {
    instance.appPreferencesRepository = appPreferencesRepository;
  }
}
