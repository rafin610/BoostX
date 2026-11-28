package com.boostx.app.data.repository;

import com.boostx.app.data.local.BoostXDatabase;
import com.boostx.app.data.local.dao.GameDao;
import com.boostx.app.data.local.dao.ProfileDao;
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
public final class ProfileRepositoryImpl_Factory implements Factory<ProfileRepositoryImpl> {
  private final Provider<BoostXDatabase> databaseProvider;

  private final Provider<ProfileDao> profileDaoProvider;

  private final Provider<GameDao> gameDaoProvider;

  private ProfileRepositoryImpl_Factory(Provider<BoostXDatabase> databaseProvider,
      Provider<ProfileDao> profileDaoProvider, Provider<GameDao> gameDaoProvider) {
    this.databaseProvider = databaseProvider;
    this.profileDaoProvider = profileDaoProvider;
    this.gameDaoProvider = gameDaoProvider;
  }

  @Override
  public ProfileRepositoryImpl get() {
    return newInstance(databaseProvider.get(), profileDaoProvider.get(), gameDaoProvider.get());
  }

  public static ProfileRepositoryImpl_Factory create(Provider<BoostXDatabase> databaseProvider,
      Provider<ProfileDao> profileDaoProvider, Provider<GameDao> gameDaoProvider) {
    return new ProfileRepositoryImpl_Factory(databaseProvider, profileDaoProvider, gameDaoProvider);
  }

  public static ProfileRepositoryImpl newInstance(BoostXDatabase database, ProfileDao profileDao,
      GameDao gameDao) {
    return new ProfileRepositoryImpl(database, profileDao, gameDao);
  }
}
