package com.boostx.app.data.repository;

import android.content.Context;
import com.boostx.app.data.source.GameScannerSource;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class InstalledAppsRepositoryImpl_Factory implements Factory<InstalledAppsRepositoryImpl> {
  private final Provider<Context> contextProvider;

  private final Provider<GameScannerSource> gameScannerSourceProvider;

  private InstalledAppsRepositoryImpl_Factory(Provider<Context> contextProvider,
      Provider<GameScannerSource> gameScannerSourceProvider) {
    this.contextProvider = contextProvider;
    this.gameScannerSourceProvider = gameScannerSourceProvider;
  }

  @Override
  public InstalledAppsRepositoryImpl get() {
    return newInstance(contextProvider.get(), gameScannerSourceProvider.get());
  }

  public static InstalledAppsRepositoryImpl_Factory create(Provider<Context> contextProvider,
      Provider<GameScannerSource> gameScannerSourceProvider) {
    return new InstalledAppsRepositoryImpl_Factory(contextProvider, gameScannerSourceProvider);
  }

  public static InstalledAppsRepositoryImpl newInstance(Context context,
      GameScannerSource gameScannerSource) {
    return new InstalledAppsRepositoryImpl(context, gameScannerSource);
  }
}
