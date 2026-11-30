package com.boostx.app.service;

import com.boostx.app.domain.analytics.AnalyticsTracker;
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
public final class ScreenCaptureService_MembersInjector implements MembersInjector<ScreenCaptureService> {
  private final Provider<CaptureStateHolder> captureStateHolderProvider;

  private final Provider<AnalyticsTracker> analyticsTrackerProvider;

  private ScreenCaptureService_MembersInjector(
      Provider<CaptureStateHolder> captureStateHolderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    this.captureStateHolderProvider = captureStateHolderProvider;
    this.analyticsTrackerProvider = analyticsTrackerProvider;
  }

  @Override
  public void injectMembers(ScreenCaptureService instance) {
    injectCaptureStateHolder(instance, captureStateHolderProvider.get());
    injectAnalyticsTracker(instance, analyticsTrackerProvider.get());
  }

  public static MembersInjector<ScreenCaptureService> create(
      Provider<CaptureStateHolder> captureStateHolderProvider,
      Provider<AnalyticsTracker> analyticsTrackerProvider) {
    return new ScreenCaptureService_MembersInjector(captureStateHolderProvider, analyticsTrackerProvider);
  }

  @InjectedFieldSignature("com.boostx.app.service.ScreenCaptureService.captureStateHolder")
  public static void injectCaptureStateHolder(ScreenCaptureService instance,
      CaptureStateHolder captureStateHolder) {
    instance.captureStateHolder = captureStateHolder;
  }

  @InjectedFieldSignature("com.boostx.app.service.ScreenCaptureService.analyticsTracker")
  public static void injectAnalyticsTracker(ScreenCaptureService instance,
      AnalyticsTracker analyticsTracker) {
    instance.analyticsTracker = analyticsTracker;
  }
}
