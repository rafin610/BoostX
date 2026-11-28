package com.boostx.app.data.repository;

import com.boostx.app.data.local.BoostXDatabase;
import com.boostx.app.data.local.dao.GameDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class GameRepositoryImpl_Factory implements Factory<GameRepositoryImpl> {
  private final Provider<BoostXDatabase> databaseProvider;

  private final Provider<GameDao> gameDaoProvider;

  private GameRepositoryImpl_Factory(Provider<BoostXDatabase> databaseProvider,
      Provider<GameDao> gameDaoProvider) {
    this.databaseProvider = databaseProvider;
    this.gameDaoProvider = gameDaoProvider;
  }

  @Override
  public GameRepositoryImpl get() {
    return newInstance(databaseProvider.get(), gameDaoProvider.get());
  }

  public static GameRepositoryImpl_Factory create(Provider<BoostXDatabase> databaseProvider,
      Provider<GameDao> gameDaoProvider) {
    return new GameRepositoryImpl_Factory(databaseProvider, gameDaoProvider);
  }

  public static GameRepositoryImpl newInstance(BoostXDatabase database, GameDao gameDao) {
    return new GameRepositoryImpl(database, gameDao);
  }
}
