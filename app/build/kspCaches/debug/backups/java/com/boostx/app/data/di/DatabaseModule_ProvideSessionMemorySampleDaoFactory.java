package com.boostx.app.data.di;

import com.boostx.app.data.local.BoostXDatabase;
import com.boostx.app.data.local.dao.SessionMemorySampleDao;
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
public final class DatabaseModule_ProvideSessionMemorySampleDaoFactory implements Factory<SessionMemorySampleDao> {
  private final Provider<BoostXDatabase> databaseProvider;

  private DatabaseModule_ProvideSessionMemorySampleDaoFactory(
      Provider<BoostXDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public SessionMemorySampleDao get() {
    return provideSessionMemorySampleDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideSessionMemorySampleDaoFactory create(
      Provider<BoostXDatabase> databaseProvider) {
    return new DatabaseModule_ProvideSessionMemorySampleDaoFactory(databaseProvider);
  }

  public static SessionMemorySampleDao provideSessionMemorySampleDao(BoostXDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideSessionMemorySampleDao(database));
  }
}
