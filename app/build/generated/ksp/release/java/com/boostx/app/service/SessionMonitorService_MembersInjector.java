package com.boostx.app.service;

import com.boostx.app.data.source.AppIconSource;
import com.boostx.app.domain.analytics.AnalyticsTracker;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import com.boostx.app.domain.repository.DeviceTelemetryRepository;
import com.boostx.app.domain.repository.MemoryRepository;
import com.boostx.app.domain.repository.ProfileRepository;
import com.boostx.app.domain.repository.SessionRepository;
import com.boostx.app.domain.usecase.MemoryCleaner;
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
public final class SessionMonitorService_MembersInjector implements MembersInjector<SessionMonitorService> {
  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<SessionRepository> sessionRepositoryProvider;

  private final Provider<AppPreferencesRepository> preferencesRepositoryProvider;

  private final Provider<DeviceTelemetryRepository> telemetryRepositoryProvider;

  private final Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider;

  private final Provider<ActiveSessionHolder> activeSessionHolderProvider;

  private final Provider<BoostNotificationHelper> notificationHelperProvider;

  private final Provider<ForegroundAppDetector> foregroundAppDetectorProvider;

  private final Provider<FloatingOverlayController> floatingOverlayControllerProvider;

  private final Provider<AppIconSource> appIconSourceProvider;

  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<MemoryCleaner> memoryCleanerProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private SessionMonitorService_MembersInjector(
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<SessionRepository> sessionRepositoryProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider,
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider,
      Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<BoostNotificationHelper> notificationHelperProvider,
      Provider<ForegroundAppDetector> foregroundAppDetectorProvider,
      Provider<FloatingOverlayController> floatingOverlayControllerProvider,
      Provider<AppIconSource> appIconSourceProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<MemoryCleaner> memoryCleanerProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.sessionRepositoryProvider = sessionRepositoryProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
    this.telemetryRepositoryProvider = telemetryRepositoryProvider;
    this.restoreSystemSettingsUseCaseProvider = restoreSystemSettingsUseCaseProvider;
    this.activeSessionHolderProvider = activeSessionHolderProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.foregroundAppDetectorProvider = foregroundAppDetectorProvider;
    this.floatingOverlayControllerProvider = floatingOverlayControllerProvider;
    this.appIconSourceProvider = appIconSourceProvider;
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.memoryCleanerProvider = memoryCleanerProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public void injectMembers(SessionMonitorService instance) {
    injectProfileRepository(instance, profileRepositoryProvider.get());
    injectSessionRepository(instance, sessionRepositoryProvider.get());
    injectPreferencesRepository(instance, preferencesRepositoryProvider.get());
    injectTelemetryRepository(instance, telemetryRepositoryProvider.get());
    injectRestoreSystemSettingsUseCase(instance, restoreSystemSettingsUseCaseProvider.get());
    injectActiveSessionHolder(instance, activeSessionHolderProvider.get());
    injectNotificationHelper(instance, notificationHelperProvider.get());
    injectForegroundAppDetector(instance, foregroundAppDetectorProvider.get());
    injectFloatingOverlayController(instance, floatingOverlayControllerProvider.get());
    injectAppIconSource(instance, appIconSourceProvider.get());
    injectMemoryRepository(instance, memoryRepositoryProvider.get());
    injectMemoryCleaner(instance, memoryCleanerProvider.get());
    injectAnalyticsTracker(instance, analyticsTrackerProvider.get());
  }

  public static MembersInjector<SessionMonitorService> create(
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<SessionRepository> sessionRepositoryProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider,
      Provider<DeviceTelemetryRepository> telemetryRepositoryProvider,
      Provider<RestoreSystemSettingsUseCase> restoreSystemSettingsUseCaseProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<BoostNotificationHelper> notificationHelperProvider,
      Provider<ForegroundAppDetector> foregroundAppDetectorProvider,
      Provider<FloatingOverlayController> floatingOverlayControllerProvider,
      Provider<AppIconSource> appIconSourceProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<MemoryCleaner> memoryCleanerProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new SessionMonitorService_MembersInjector(profileRepositoryProvider, sessionRepositoryProvider, preferencesRepositoryProvider, telemetryRepositoryProvider, restoreSystemSettingsUseCaseProvider, activeSessionHolderProvider, notificationHelperProvider, foregroundAppDetectorProvider, floatingOverlayControllerProvider, appIconSourceProvider, memoryRepositoryProvider, memoryCleanerProvider, analyticsTrackerProvider);
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.profileRepository")
  public static void injectProfileRepository(SessionMonitorService instance,
      ProfileRepository profileRepository) {
    instance.profileRepository = profileRepository;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.sessionRepository")
  public static void injectSessionRepository(SessionMonitorService instance,
      SessionRepository sessionRepository) {
    instance.sessionRepository = sessionRepository;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.preferencesRepository")
  public static void injectPreferencesRepository(SessionMonitorService instance,
      AppPreferencesRepository preferencesRepository) {
    instance.preferencesRepository = preferencesRepository;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.telemetryRepository")
  public static void injectTelemetryRepository(SessionMonitorService instance,
      DeviceTelemetryRepository telemetryRepository) {
    instance.telemetryRepository = telemetryRepository;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.restoreSystemSettingsUseCase")
  public static void injectRestoreSystemSettingsUseCase(SessionMonitorService instance,
      RestoreSystemSettingsUseCase restoreSystemSettingsUseCase) {
    instance.restoreSystemSettingsUseCase = restoreSystemSettingsUseCase;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.activeSessionHolder")
  public static void injectActiveSessionHolder(SessionMonitorService instance,
      ActiveSessionHolder activeSessionHolder) {
    instance.activeSessionHolder = activeSessionHolder;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.notificationHelper")
  public static void injectNotificationHelper(SessionMonitorService instance,
      BoostNotificationHelper notificationHelper) {
    instance.notificationHelper = notificationHelper;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.foregroundAppDetector")
  public static void injectForegroundAppDetector(SessionMonitorService instance,
      ForegroundAppDetector foregroundAppDetector) {
    instance.foregroundAppDetector = foregroundAppDetector;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.floatingOverlayController")
  public static void injectFloatingOverlayController(SessionMonitorService instance,
      FloatingOverlayController floatingOverlayController) {
    instance.floatingOverlayController = floatingOverlayController;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.appIconSource")
  public static void injectAppIconSource(SessionMonitorService instance,
      AppIconSource appIconSource) {
    instance.appIconSource = appIconSource;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.memoryRepository")
  public static void injectMemoryRepository(SessionMonitorService instance,
      MemoryRepository memoryRepository) {
    instance.memoryRepository = memoryRepository;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.memoryCleaner")
  public static void injectMemoryCleaner(SessionMonitorService instance,
      MemoryCleaner memoryCleaner) {
    instance.memoryCleaner = memoryCleaner;
  }

  @InjectedFieldSignature("com.boostx.app.service.SessionMonitorService.analyticsTracker")
  public static void injectAnalyticsTracker(SessionMonitorService instance,
      AnalyticsTracker analyticsTracker) {
    instance.analyticsTracker = analyticsTracker;
  }
}
