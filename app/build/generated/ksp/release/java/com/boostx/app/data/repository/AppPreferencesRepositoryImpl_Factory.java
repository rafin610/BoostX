package com.boostx.app.data.repository;

import com.boostx.app.data.local.datastore.AppSettingsDataStore;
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
public final class AppPreferencesRepositoryImpl_Factory implements Factory<AppPreferencesRepositoryImpl> {
  private final Provider<AppSettingsDataStore> dataStoreProvider;

  private AppPreferencesRepositoryImpl_Factory(Provider<AppSettingsDataStore> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public AppPreferencesRepositoryImpl get() {
    return newInstance(dataStoreProvider.get());
  }

  public static AppPreferencesRepositoryImpl_Factory create(
      Provider<AppSettingsDataStore> dataStoreProvider) {
    return new AppPreferencesRepositoryImpl_Factory(dataStoreProvider);
  }

  public static AppPreferencesRepositoryImpl newInstance(AppSettingsDataStore dataStore) {
    return new AppPreferencesRepositoryImpl(dataStore);
  }
}
