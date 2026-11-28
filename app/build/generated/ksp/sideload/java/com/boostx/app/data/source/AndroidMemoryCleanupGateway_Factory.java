package com.boostx.app.data.source;

import android.content.Context;
import com.boostx.app.service.ForegroundAppDetector;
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
public final class AndroidMemoryCleanupGateway_Factory implements Factory<AndroidMemoryCleanupGateway> {
  private final Provider<Context> contextProvider;

  private final Provider<ForegroundAppDetector> foregroundAppDetectorProvider;

  private AndroidMemoryCleanupGateway_Factory(Provider<Context> contextProvider,
      Provider<ForegroundAppDetector> foregroundAppDetectorProvider) {
    this.contextProvider = contextProvider;
    this.foregroundAppDetectorProvider = foregroundAppDetectorProvider;
  }

  @Override
  public AndroidMemoryCleanupGateway get() {
    return newInstance(contextProvider.get(), foregroundAppDetectorProvider.get());
  }

  public static AndroidMemoryCleanupGateway_Factory create(Provider<Context> contextProvider,
      Provider<ForegroundAppDetector> foregroundAppDetectorProvider) {
    return new AndroidMemoryCleanupGateway_Factory(contextProvider, foregroundAppDetectorProvider);
  }

  public static AndroidMemoryCleanupGateway newInstance(Context context,
      ForegroundAppDetector foregroundAppDetector) {
    return new AndroidMemoryCleanupGateway(context, foregroundAppDetector);
  }
}
