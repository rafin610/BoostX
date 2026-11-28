package com.boostx.app.data.source;

import android.content.Context;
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
public final class GameScannerSource_Factory implements Factory<GameScannerSource> {
  private final Provider<Context> contextProvider;

  private GameScannerSource_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public GameScannerSource get() {
    return newInstance(contextProvider.get());
  }

  public static GameScannerSource_Factory create(Provider<Context> contextProvider) {
    return new GameScannerSource_Factory(contextProvider);
  }

  public static GameScannerSource newInstance(Context context) {
    return new GameScannerSource(context);
  }
}
