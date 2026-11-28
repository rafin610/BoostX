package com.boostx.app.ui.screens.profiles;

import android.content.Context;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import com.boostx.app.domain.repository.GameRepository;
import com.boostx.app.domain.repository.MemoryRepository;
import com.boostx.app.domain.repository.ProfileRepository;
import com.boostx.app.domain.usecase.TestConnectionUseCase;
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
public final class ProfilesViewModel_Factory implements Factory<ProfilesViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<GameRepository> gameRepositoryProvider;

  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<AppPreferencesRepository> appPreferencesRepositoryProvider;

  private final Provider<TestConnectionUseCase> testConnectionUseCaseProvider;

  private ProfilesViewModel_Factory(Provider<Context> contextProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<GameRepository> gameRepositoryProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<TestConnectionUseCase> testConnectionUseCaseProvider) {
    this.contextProvider = contextProvider;
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.gameRepositoryProvider = gameRepositoryProvider;
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.appPreferencesRepositoryProvider = appPreferencesRepositoryProvider;
    this.testConnectionUseCaseProvider = testConnectionUseCaseProvider;
  }

  @Override
  public ProfilesViewModel get() {
    return newInstance(contextProvider.get(), profileRepositoryProvider.get(), gameRepositoryProvider.get(), memoryRepositoryProvider.get(), appPreferencesRepositoryProvider.get(), testConnectionUseCaseProvider.get());
  }

  public static ProfilesViewModel_Factory create(Provider<Context> contextProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<GameRepository> gameRepositoryProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<AppPreferencesRepository> appPreferencesRepositoryProvider,
      Provider<TestConnectionUseCase> testConnectionUseCaseProvider) {
    return new ProfilesViewModel_Factory(contextProvider, profileRepositoryProvider, gameRepositoryProvider, memoryRepositoryProvider, appPreferencesRepositoryProvider, testConnectionUseCaseProvider);
  }

  public static ProfilesViewModel newInstance(Context context, ProfileRepository profileRepository,
      GameRepository gameRepository, MemoryRepository memoryRepository,
      AppPreferencesRepository appPreferencesRepository,
      TestConnectionUseCase testConnectionUseCase) {
    return new ProfilesViewModel(context, profileRepository, gameRepository, memoryRepository, appPreferencesRepository, testConnectionUseCase);
  }
}
