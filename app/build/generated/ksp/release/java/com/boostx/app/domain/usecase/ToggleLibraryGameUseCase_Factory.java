package com.boostx.app.domain.usecase;

import com.boostx.app.domain.repository.GameRepository;
import com.boostx.app.domain.repository.ProfileRepository;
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
public final class ToggleLibraryGameUseCase_Factory implements Factory<ToggleLibraryGameUseCase> {
  private final Provider<GameRepository> gameRepositoryProvider;

  private final Provider<ProfileRepository> profileRepositoryProvider;

  private ToggleLibraryGameUseCase_Factory(Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider) {
    this.gameRepositoryProvider = gameRepositoryProvider;
    this.profileRepositoryProvider = profileRepositoryProvider;
  }

  @Override
  public ToggleLibraryGameUseCase get() {
    return newInstance(gameRepositoryProvider.get(), profileRepositoryProvider.get());
  }

  public static ToggleLibraryGameUseCase_Factory create(
      Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider) {
    return new ToggleLibraryGameUseCase_Factory(gameRepositoryProvider, profileRepositoryProvider);
  }

  public static ToggleLibraryGameUseCase newInstance(GameRepository gameRepository,
      ProfileRepository profileRepository) {
    return new ToggleLibraryGameUseCase(gameRepository, profileRepository);
  }
}
