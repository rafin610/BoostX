package com.boostx.app.data.repository;

import com.boostx.app.data.source.BatteryInfoSource;
import com.boostx.app.data.source.MemoryInfoSource;
import com.boostx.app.data.source.NetworkInfoSource;
import com.boostx.app.data.source.ThermalInfoSource;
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
public final class DeviceTelemetryRepositoryImpl_Factory implements Factory<DeviceTelemetryRepositoryImpl> {
  private final Provider<MemoryInfoSource> memoryInfoSourceProvider;

  private final Provider<BatteryInfoSource> batteryInfoSourceProvider;

  private final Provider<ThermalInfoSource> thermalInfoSourceProvider;

  private final Provider<NetworkInfoSource> networkInfoSourceProvider;

  private DeviceTelemetryRepositoryImpl_Factory(Provider<MemoryInfoSource> memoryInfoSourceProvider,
      Provider<BatteryInfoSource> batteryInfoSourceProvider,
      Provider<ThermalInfoSource> thermalInfoSourceProvider,
      Provider<NetworkInfoSource> networkInfoSourceProvider) {
    this.memoryInfoSourceProvider = memoryInfoSourceProvider;
    this.batteryInfoSourceProvider = batteryInfoSourceProvider;
    this.thermalInfoSourceProvider = thermalInfoSourceProvider;
    this.networkInfoSourceProvider = networkInfoSourceProvider;
  }

  @Override
  public DeviceTelemetryRepositoryImpl get() {
    return newInstance(memoryInfoSourceProvider.get(), batteryInfoSourceProvider.get(), thermalInfoSourceProvider.get(), networkInfoSourceProvider.get());
  }

  public static DeviceTelemetryRepositoryImpl_Factory create(
      Provider<MemoryInfoSource> memoryInfoSourceProvider,
      Provider<BatteryInfoSource> batteryInfoSourceProvider,
      Provider<ThermalInfoSource> thermalInfoSourceProvider,
      Provider<NetworkInfoSource> networkInfoSourceProvider) {
    return new DeviceTelemetryRepositoryImpl_Factory(memoryInfoSourceProvider, batteryInfoSourceProvider, thermalInfoSourceProvider, networkInfoSourceProvider);
  }

  public static DeviceTelemetryRepositoryImpl newInstance(MemoryInfoSource memoryInfoSource,
      BatteryInfoSource batteryInfoSource, ThermalInfoSource thermalInfoSource,
      NetworkInfoSource networkInfoSource) {
    return new DeviceTelemetryRepositoryImpl(memoryInfoSource, batteryInfoSource, thermalInfoSource, networkInfoSource);
  }
}
