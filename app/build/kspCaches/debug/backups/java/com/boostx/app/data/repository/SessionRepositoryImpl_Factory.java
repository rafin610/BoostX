package com.boostx.app.data.repository;

import com.boostx.app.data.local.BoostXDatabase;
import com.boostx.app.data.local.dao.GameDao;
import com.boostx.app.data.local.dao.SessionDao;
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
public final class SessionRepositoryImpl_Factory implements Factory<SessionRepositoryImpl> {
  private final Provider<BoostXDatabase> databaseProvider;

  private final Provider<SessionDao> sessionDaoProvider;

  private final Provider<GameDao> gameDaoProvider;

  private SessionRepositoryImpl_Factory(Provider<BoostXDatabase> databaseProvider,
      Provider<SessionDao> sessionDaoProvider, Provider<GameDao> gameDaoProvider) {
    this.databaseProvider = databaseProvider;
    this.sessionDaoProvider = sessionDaoProvider;
    this.gameDaoProvider = gameDaoProvider;
  }

  @Override
  public SessionRepositoryImpl get() {
    return newInstance(databaseProvider.get(), sessionDaoProvider.get(), gameDaoProvider.get());
  }

  public static SessionRepositoryImpl_Factory create(Provider<BoostXDatabase> databaseProvider,
      Provider<SessionDao> sessionDaoProvider, Provider<GameDao> gameDaoProvider) {
    return new SessionRepositoryImpl_Factory(databaseProvider, sessionDaoProvider, gameDaoProvider);
  }

  public static SessionRepositoryImpl newInstance(BoostXDatabase database, SessionDao sessionDao,
      GameDao gameDao) {
    return new SessionRepositoryImpl(database, sessionDao, gameDao);
  }
}
