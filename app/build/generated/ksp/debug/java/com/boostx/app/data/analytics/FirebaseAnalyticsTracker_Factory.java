package com.boostx.app.data.analytics;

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
public final class FirebaseAnalyticsTracker_Factory implements Factory<FirebaseAnalyticsTracker> {
  private final Provider<Context> contextProvider;

  private FirebaseAnalyticsTracker_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public FirebaseAnalyticsTracker get() {
    return newInstance(contextProvider.get());
  }

  public static FirebaseAnalyticsTracker_Factory create(Provider<Context> contextProvider) {
    return new FirebaseAnalyticsTracker_Factory(contextProvider);
  }

  public static FirebaseAnalyticsTracker newInstance(Context context) {
    return new FirebaseAnalyticsTracker(context);
  }
}
