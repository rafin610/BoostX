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
public final class AppIconSource_Factory implements Factory<AppIconSource> {
  private final Provider<Context> contextProvider;

  private AppIconSource_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AppIconSource get() {
    return newInstance(contextProvider.get());
  }

  public static AppIconSource_Factory create(Provider<Context> contextProvider) {
    return new AppIconSource_Factory(contextProvider);
  }

  public static AppIconSource newInstance(Context context) {
    return new AppIconSource(context);
  }
}
