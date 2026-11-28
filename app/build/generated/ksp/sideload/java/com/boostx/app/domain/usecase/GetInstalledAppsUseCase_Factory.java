package com.boostx.app.domain.usecase;

import com.boostx.app.domain.repository.GameRepository;
import com.boostx.app.domain.repository.InstalledAppsRepository;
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
public final class GetInstalledAppsUseCase_Factory implements Factory<GetInstalledAppsUseCase> {
  private final Provider<InstalledAppsRepository> installedAppsRepositoryProvider;

  private final Provider<GameRepository> gameRepositoryProvider;

  private GetInstalledAppsUseCase_Factory(
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<GameRepository> gameRepositoryProvider) {
    this.installedAppsRepositoryProvider = installedAppsRepositoryProvider;
    this.gameRepositoryProvider = gameRepositoryProvider;
  }

  @Override
  public GetInstalledAppsUseCase get() {
    return newInstance(installedAppsRepositoryProvider.get(), gameRepositoryProvider.get());
  }

  public static GetInstalledAppsUseCase_Factory create(
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<GameRepository> gameRepositoryProvider) {
    return new GetInstalledAppsUseCase_Factory(installedAppsRepositoryProvider, gameRepositoryProvider);
  }

  public static GetInstalledAppsUseCase newInstance(InstalledAppsRepository installedAppsRepository,
      GameRepository gameRepository) {
    return new GetInstalledAppsUseCase(installedAppsRepository, gameRepository);
  }
}
