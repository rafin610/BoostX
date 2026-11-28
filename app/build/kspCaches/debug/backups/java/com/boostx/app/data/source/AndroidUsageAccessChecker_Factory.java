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
public final class AndroidUsageAccessChecker_Factory implements Factory<AndroidUsageAccessChecker> {
  private final Provider<Context> contextProvider;

  private AndroidUsageAccessChecker_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AndroidUsageAccessChecker get() {
    return newInstance(contextProvider.get());
  }

  public static AndroidUsageAccessChecker_Factory create(Provider<Context> contextProvider) {
    return new AndroidUsageAccessChecker_Factory(contextProvider);
  }

  public static AndroidUsageAccessChecker newInstance(Context context) {
    return new AndroidUsageAccessChecker(context);
  }
}
