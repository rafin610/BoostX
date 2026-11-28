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
public final class MemoryInfoSource_Factory implements Factory<MemoryInfoSource> {
  private final Provider<Context> contextProvider;

  private MemoryInfoSource_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public MemoryInfoSource get() {
    return newInstance(contextProvider.get());
  }

  public static MemoryInfoSource_Factory create(Provider<Context> contextProvider) {
    return new MemoryInfoSource_Factory(contextProvider);
  }

  public static MemoryInfoSource newInstance(Context context) {
    return new MemoryInfoSource(context);
  }
}
