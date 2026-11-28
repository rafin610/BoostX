package com.boostx.app.ui.screens.stats;

import com.boostx.app.data.source.AppIconLoader;
import com.boostx.app.domain.repository.GameRepository;
import com.boostx.app.domain.repository.MemoryRepository;
import com.boostx.app.domain.repository.SessionRepository;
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
public final class StatsViewModel_Factory implements Factory<StatsViewModel> {
  private final Provider<SessionRepository> sessionRepositoryProvider;

  private final Provider<GameRepository> gameRepositoryProvider;

  private final Provider<MemoryRepository> memoryRepositoryProvider;

  private final Provider<AppIconLoader> appIconLoaderProvider;

  private StatsViewModel_Factory(Provider<SessionRepository> sessionRepositoryProvider,
      Provider<GameRepository> gameRepositoryProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<AppIconLoader> appIconLoaderProvider) {
    this.sessionRepositoryProvider = sessionRepositoryProvider;
    this.gameRepositoryProvider = gameRepositoryProvider;
    this.memoryRepositoryProvider = memoryRepositoryProvider;
    this.appIconLoaderProvider = appIconLoaderProvider;
  }

  @Override
  public StatsViewModel get() {
    return newInstance(sessionRepositoryProvider.get(), gameRepositoryProvider.get(), memoryRepositoryProvider.get(), appIconLoaderProvider.get());
  }

  public static StatsViewModel_Factory create(Provider<SessionRepository> sessionRepositoryProvider,
      Provider<GameRepository> gameRepositoryProvider,
      Provider<MemoryRepository> memoryRepositoryProvider,
      Provider<AppIconLoader> appIconLoaderProvider) {
    return new StatsViewModel_Factory(sessionRepositoryProvider, gameRepositoryProvider, memoryRepositoryProvider, appIconLoaderProvider);
  }

  public static StatsViewModel newInstance(SessionRepository sessionRepository,
      GameRepository gameRepository, MemoryRepository memoryRepository,
      AppIconLoader appIconLoader) {
    return new StatsViewModel(sessionRepository, gameRepository, memoryRepository, appIconLoader);
  }
}
