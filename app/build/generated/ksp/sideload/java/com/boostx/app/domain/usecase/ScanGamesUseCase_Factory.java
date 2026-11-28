package com.boostx.app.domain.usecase;

import com.boostx.app.domain.repository.GameRepository;
import com.boostx.app.domain.repository.InstalledAppsRepository;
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
public final class ScanGamesUseCase_Factory implements Factory<ScanGamesUseCase> {
  private final Provider<GameRepository> gameRepositoryProvider;

  private final Provider<ProfileRepository> profileRepositoryProvider;

  private final Provider<InstalledAppsRepository> installedAppsRepositoryProvider;

  private ScanGamesUseCase_Factory(Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider) {
    this.gameRepositoryProvider = gameRepositoryProvider;
    this.profileRepositoryProvider = profileRepositoryProvider;
    this.installedAppsRepositoryProvider = installedAppsRepositoryProvider;
  }

  @Override
  public ScanGamesUseCase get() {
    return newInstance(gameRepositoryProvider.get(), profileRepositoryProvider.get(), installedAppsRepositoryProvider.get());
  }

  public static ScanGamesUseCase_Factory create(Provider<GameRepository> gameRepositoryProvider,
      Provider<ProfileRepository> profileRepositoryProvider,
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider) {
    return new ScanGamesUseCase_Factory(gameRepositoryProvider, profileRepositoryProvider, installedAppsRepositoryProvider);
  }

  public static ScanGamesUseCase newInstance(GameRepository gameRepository,
      ProfileRepository profileRepository, InstalledAppsRepository installedAppsRepository) {
    return new ScanGamesUseCase(gameRepository, profileRepository, installedAppsRepository);
  }
}
