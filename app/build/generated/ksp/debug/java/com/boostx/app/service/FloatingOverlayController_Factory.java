package com.boostx.app.service;

import android.content.Context;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class FloatingOverlayController_Factory implements Factory<FloatingOverlayController> {
  private final Provider<Context> contextProvider;

  private final Provider<ActiveSessionHolder> activeSessionHolderProvider;

  private final Provider<CaptureStateHolder> captureStateHolderProvider;

  private final Provider<AppPreferencesRepository> preferencesRepositoryProvider;

  private FloatingOverlayController_Factory(Provider<Context> contextProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<CaptureStateHolder> captureStateHolderProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.activeSessionHolderProvider = activeSessionHolderProvider;
    this.captureStateHolderProvider = captureStateHolderProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  @Override
  public FloatingOverlayController get() {
    return newInstance(contextProvider.get(), activeSessionHolderProvider.get(), captureStateHolderProvider.get(), preferencesRepositoryProvider.get());
  }

  public static FloatingOverlayController_Factory create(Provider<Context> contextProvider,
      Provider<ActiveSessionHolder> activeSessionHolderProvider,
      Provider<CaptureStateHolder> captureStateHolderProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider) {
    return new FloatingOverlayController_Factory(contextProvider, activeSessionHolderProvider, captureStateHolderProvider, preferencesRepositoryProvider);
  }

  public static FloatingOverlayController newInstance(Context context,
      ActiveSessionHolder activeSessionHolder, CaptureStateHolder captureStateHolder,
      AppPreferencesRepository preferencesRepository) {
    return new FloatingOverlayController(context, activeSessionHolder, captureStateHolder, preferencesRepository);
  }
}
