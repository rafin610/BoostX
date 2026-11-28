package com.boostx.app.data.source;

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
public final class AndroidSystemSettingsController_Factory implements Factory<AndroidSystemSettingsController> {
  private final Provider<Context> contextProvider;

  private final Provider<AppPreferencesRepository> preferencesRepositoryProvider;

  private AndroidSystemSettingsController_Factory(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  @Override
  public AndroidSystemSettingsController get() {
    return newInstance(contextProvider.get(), preferencesRepositoryProvider.get());
  }

  public static AndroidSystemSettingsController_Factory create(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider) {
    return new AndroidSystemSettingsController_Factory(contextProvider, preferencesRepositoryProvider);
  }

  public static AndroidSystemSettingsController newInstance(Context context,
      AppPreferencesRepository preferencesRepository) {
    return new AndroidSystemSettingsController(context, preferencesRepository);
  }
}
