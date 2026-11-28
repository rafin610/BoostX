package com.boostx.app.data.di;

import com.boostx.app.data.local.BoostXDatabase;
import com.boostx.app.data.local.dao.KeepAppDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideKeepAppDaoFactory implements Factory<KeepAppDao> {
  private final Provider<BoostXDatabase> databaseProvider;

  private DatabaseModule_ProvideKeepAppDaoFactory(Provider<BoostXDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public KeepAppDao get() {
    return provideKeepAppDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideKeepAppDaoFactory create(
      Provider<BoostXDatabase> databaseProvider) {
    return new DatabaseModule_ProvideKeepAppDaoFactory(databaseProvider);
  }

  public static KeepAppDao provideKeepAppDao(BoostXDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideKeepAppDao(database));
  }
}
