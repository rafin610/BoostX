package com.boostx.app.ui.screens.onboarding;

import android.content.Context;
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

  private OnboardingViewModel_Factory(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(contextProvider.get(), appPreferencesRepositoryProvider.get());
  }

  public static OnboardingViewModel_Factory create(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider) {
    return new OnboardingViewModel_Factory(contextProvider, appPreferencesRepositoryProvider);
  }

  public static OnboardingViewModel newInstance(Context context,
      AppPreferencesRepository appPreferencesRepository) {
    return new OnboardingViewModel(context, appPreferencesRepository);
  }
}
