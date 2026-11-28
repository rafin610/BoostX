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
public final class BatteryInfoSource_Factory implements Factory<BatteryInfoSource> {
  private final Provider<Context> contextProvider;

  private BatteryInfoSource_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public BatteryInfoSource get() {
    return newInstance(contextProvider.get());
  }

  public static BatteryInfoSource_Factory create(Provider<Context> contextProvider) {
    return new BatteryInfoSource_Factory(contextProvider);
  }

  public static BatteryInfoSource newInstance(Context context) {
    return new BatteryInfoSource(context);
  }
}
