package com.boostx.app.data.di;

import android.content.Context;
import com.boostx.app.data.local.BoostXDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class DatabaseModule_ProvideBoostXDatabaseFactory implements Factory<BoostXDatabase> {
  private final Provider<Context> contextProvider;

  private DatabaseModule_ProvideBoostXDatabaseFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public BoostXDatabase get() {
    return provideBoostXDatabase(contextProvider.get());
  }

  public static DatabaseModule_ProvideBoostXDatabaseFactory create(
      Provider<Context> contextProvider) {
    return new DatabaseModule_ProvideBoostXDatabaseFactory(contextProvider);
  }

  public static BoostXDatabase provideBoostXDatabase(Context context) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideBoostXDatabase(context));
  }
}
