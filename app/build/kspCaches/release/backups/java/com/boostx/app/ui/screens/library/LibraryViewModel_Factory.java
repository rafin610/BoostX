package com.boostx.app.ui.screens.library;

import com.boostx.app.data.source.AppIconSource;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import com.boostx.app.domain.repository.DeviceTelemetryRepository;
import com.boostx.app.domain.repository.GameRepository;
import com.boostx.app.domain.repository.InstalledAppsRepository;
import com.boostx.app.domain.repository.MemoryRepository;
import com.boostx.app.domain.repository.ProfileRepository;
import com.boostx.app.domain.usecase.GetInstalledAppsUseCase;
import com.boostx.app.domain.usecase.ScanGamesUseCase;
import com.boostx.app.domain.usecase.ToggleLibraryGameUseCase;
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
public final class LibraryViewModel_Factory implements Factory<LibraryViewModel> {
  private final Provider<GameRepository> gameRepositoryProvider;

  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private final Provider<DeviceTelemetryRepository> telemetryRepositoryProvider;

  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<InstalledAppsRepository> installedAppsRepositoryProvider;

  private final Provider<ScanGamesUseCase> scanGamesUseCaseProvider;

  private final Provider<GetInstalledAppsUseCase> getInstalledAppsUseCaseProvider;

  private final Provider<ToggleLibraryGameUseCase> toggleLibraryGameUseCaseProvider;

  private final Provider<AppIconSource> appIconSourceProvider;

  private LibraryViewModel_Factory(Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider,
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<ScanGamesUseCase> scanGamesUseCaseProvider,
      Provider<GetInstalledAppsUseCase> getInstalledAppsUseCaseProvider,
      Provider<ToggleLibraryGameUseCase> toggleLibraryGameUseCaseProvider,
      Provider<AppIconSource> appIconSourceProvider) {
    this.gameRepositoryProvider = gameRepositoryProvider;
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
    this.telemetryRepositoryProvider = telemetryRepositoryProvider;
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.installedAppsRepositoryProvider = installedAppsRepositoryProvider;
    this.scanGamesUseCaseProvider = scanGamesUseCaseProvider;
    this.getInstalledAppsUseCaseProvider = getInstalledAppsUseCaseProvider;
    this.toggleLibraryGameUseCaseProvider = toggleLibraryGameUseCaseProvider;
    this.appIconSourceProvider = appIconSourceProvider;
  }

  @Override
  public LibraryViewModel get() {
    return newInstance(gameRepositoryProvider.get(), profileRepositoryProvider.get(), appPreferencesRepositoryProvider.get(), analyticsTrackerProvider.get(), telemetryRepositoryProvider.get(), memoryRepositoryProvider.get(), installedAppsRepositoryProvider.get(), scanGamesUseCaseProvider.get(), getInstalledAppsUseCaseProvider.get(), toggleLibraryGameUseCaseProvider.get(), appIconSourceProvider.get());
  }

  public static LibraryViewModel_Factory create(Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider,
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<ScanGamesUseCase> scanGamesUseCaseProvider,
      Provider<GetInstalledAppsUseCase> getInstalledAppsUseCaseProvider,
      Provider<ToggleLibraryGameUseCase> toggleLibraryGameUseCaseProvider,
      Provider<AppIconSource> appIconSourceProvider) {
    return new LibraryViewModel_Factory(gameRepositoryProvider, profileRepositoryProvider, appPreferencesRepositoryProvider, analyticsTrackerProvider, telemetryRepositoryProvider, memoryRepositoryProvider, installedAppsRepositoryProvider, scanGamesUseCaseProvider, getInstalledAppsUseCaseProvider, toggleLibraryGameUseCaseProvider, appIconSourceProvider);
  }

  public static LibraryViewModel newInstance(GameRepository gameRepository,
      ProfileRepository profileRepository, AppPreferencesRepository appPreferencesRepository,
      AnalyticsTracker analyticsTracker, DeviceTelemetryRepository telemetryRepository,
      MemoryRepository memoryRepository, InstalledAppsRepository installedAppsRepository,
      ScanGamesUseCase scanGamesUseCase, GetInstalledAppsUseCase getInstalledAppsUseCase,
      ToggleLibraryGameUseCase toggleLibraryGameUseCase, AppIconSource appIconSource) {
    return new LibraryViewModel(gameRepository, profileRepository, appPreferencesRepository, analyticsTracker, telemetryRepository, memoryRepository, installedAppsRepository, scanGamesUseCase, getInstalledAppsUseCase, toggleLibraryGameUseCase, appIconSource);
  }
}
