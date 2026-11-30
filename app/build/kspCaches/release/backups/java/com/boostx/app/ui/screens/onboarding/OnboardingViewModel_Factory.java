package com.boostx.app.ui.screens.onboarding;

import android.content.Context;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.AppPreferencesRepository;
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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private OnboardingViewModel_Factory(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.contextProvider = contextProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(contextProvider.get(), appPreferencesRepositoryProvider.get(), analyticsTrackerProvider.get());
  }

  public static OnboardingViewModel_Factory create(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new OnboardingViewModel_Factory(contextProvider, appPreferencesRepositoryProvider, analyticsTrackerProvider);
  }

  public static OnboardingViewModel newInstance(Context context,
      AppPreferencesRepository appPreferencesRepository, AnalyticsTracker analyticsTracker) {
    return new OnboardingViewModel(context, appPreferencesRepository, analyticsTracker);
  }
}
