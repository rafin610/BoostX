package com.boostx.app.ui.screens.tools;

import android.content.Context;
import com.boostx.app.data.source.AppIconSource;
import com.boostx.app.data.source.ToolsSystemSource;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import com.boostx.app.domain.repository.DeviceTelemetryRepository;
import com.boostx.app.domain.repository.GameRepository;
import com.boostx.app.domain.repository.ProfileRepository;
import com.boostx.app.domain.usecase.TestConnectionUseCase;
import com.boostx.app.service.CaptureStateHolder;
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
public final class ToolsViewModel_Factory implements Factory<ToolsViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<GameRepository> gameRepositoryProvider;

  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private final Provider<DeviceTelemetryRepository> telemetryRepositoryProvider;

  private final Provider<TestConnectionUseCase> testConnectionUseCaseProvider;

  private final Provider<ToolsSystemSource> toolsSystemSourceProvider;

  private final Provider<AppIconSource> appIconSourceProvider;

  private final Provider<CaptureStateHolder> captureStateHolderProvider;

  private ToolsViewModel_Factory(Provider<Context> contextProvider,
      Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider,
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider,
      Provider<TestConnectionUseCase> testConnectionUseCaseProvider,
      Provider<ToolsSystemSource> toolsSystemSourceProvider,
      Provider<AppIconSource> appIconSourceProvider,
      Provider<CaptureStateHolder> captureStateHolderProvider) {
    this.contextProvider = contextProvider;
    this.gameRepositoryProvider = gameRepositoryProvider;
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
    this.telemetryRepositoryProvider = telemetryRepositoryProvider;
    this.testConnectionUseCaseProvider = testConnectionUseCaseProvider;
    this.toolsSystemSourceProvider = toolsSystemSourceProvider;
    this.appIconSourceProvider = appIconSourceProvider;
    this.captureStateHolderProvider = captureStateHolderProvider;
  }

  @Override
  public ToolsViewModel get() {
    return newInstance(contextProvider.get(), gameRepositoryProvider.get(), profileRepositoryProvider.get(), appPreferencesRepositoryProvider.get(), analyticsTrackerProvider.get(), telemetryRepositoryProvider.get(), testConnectionUseCaseProvider.get(), toolsSystemSourceProvider.get(), appIconSourceProvider.get(), captureStateHolderProvider.get());
  }

  public static ToolsViewModel_Factory create(Provider<Context> contextProvider,
      Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider,
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider,
      Provider<TestConnectionUseCase> testConnectionUseCaseProvider,
      Provider<ToolsSystemSource> toolsSystemSourceProvider,
      Provider<AppIconSource> appIconSourceProvider,
      Provider<CaptureStateHolder> captureStateHolderProvider) {
    return new ToolsViewModel_Factory(contextProvider, gameRepositoryProvider, profileRepositoryProvider, appPreferencesRepositoryProvider, analyticsTrackerProvider, telemetryRepositoryProvider, testConnectionUseCaseProvider, toolsSystemSourceProvider, appIconSourceProvider, captureStateHolderProvider);
  }

  public static ToolsViewModel newInstance(Context context, GameRepository gameRepository,
      ProfileRepository profileRepository, AppPreferencesRepository appPreferencesRepository,
      AnalyticsTracker analyticsTracker, DeviceTelemetryRepository telemetryRepository,
      TestConnectionUseCase testConnectionUseCase, ToolsSystemSource toolsSystemSource,
      AppIconSource appIconSource, CaptureStateHolder captureStateHolder) {
    return new ToolsViewModel(context, gameRepository, profileRepository, appPreferencesRepository, analyticsTracker, telemetryRepository, testConnectionUseCase, toolsSystemSource, appIconSource, captureStateHolder);
  }
}
