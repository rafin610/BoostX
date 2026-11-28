package com.boostx.app.service;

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

  private ScreenCaptureService_MembersInjector(
      Provider<CaptureStateHolder> captureStateHolderProvider) {
    this.captureStateHolderProvider = captureStateHolderProvider;
  }

  @Override
  public void injectMembers(ScreenCaptureService instance) {
    injectCaptureStateHolder(instance, captureStateHolderProvider.get());
  }

  public static MembersInjector<ScreenCaptureService> create(
      Provider<CaptureStateHolder> captureStateHolderProvider) {
    return new ScreenCaptureService_MembersInjector(captureStateHolderProvider);
  }

  @InjectedFieldSignature("com.boostx.app.service.ScreenCaptureService.captureStateHolder")
  public static void injectCaptureStateHolder(ScreenCaptureService instance,
      CaptureStateHolder captureStateHolder) {
    instance.captureStateHolder = captureStateHolder;
  }
}
