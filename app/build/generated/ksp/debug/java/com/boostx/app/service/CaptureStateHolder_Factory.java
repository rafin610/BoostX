package com.boostx.app.service;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class CaptureStateHolder_Factory implements Factory<CaptureStateHolder> {
  @Override
  public CaptureStateHolder get() {
    return newInstance();
  }

  public static CaptureStateHolder_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static CaptureStateHolder newInstance() {
    return new CaptureStateHolder();
  }

  private static final class InstanceHolder {
    static final CaptureStateHolder_Factory INSTANCE = new CaptureStateHolder_Factory();
  }
}
