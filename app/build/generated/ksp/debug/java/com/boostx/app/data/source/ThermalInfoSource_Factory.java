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
public final class ThermalInfoSource_Factory implements Factory<ThermalInfoSource> {
  private final Provider<Context> contextProvider;

  private final Provider<BatteryInfoSource> batteryInfoSourceProvider;

  private ThermalInfoSource_Factory(Provider<Context> contextProvider,
      Provider<BatteryInfoSource> batteryInfoSourceProvider) {
    this.contextProvider = contextProvider;
    this.batteryInfoSourceProvider = batteryInfoSourceProvider;
  }

  @Override
  public ThermalInfoSource get() {
    return newInstance(contextProvider.get(), batteryInfoSourceProvider.get());
  }

  public static ThermalInfoSource_Factory create(Provider<Context> contextProvider,
      Provider<BatteryInfoSource> batteryInfoSourceProvider) {
    return new ThermalInfoSource_Factory(contextProvider, batteryInfoSourceProvider);
  }

  public static ThermalInfoSource newInstance(Context context,
      BatteryInfoSource batteryInfoSource) {
    return new ThermalInfoSource(context, batteryInfoSource);
  }
}
