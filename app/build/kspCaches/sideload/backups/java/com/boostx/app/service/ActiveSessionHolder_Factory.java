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
public final class ActiveSessionHolder_Factory implements Factory<ActiveSessionHolder> {
  @Override
  public ActiveSessionHolder get() {
    return newInstance();
  }

  public static ActiveSessionHolder_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ActiveSessionHolder newInstance() {
    return new ActiveSessionHolder();
  }

  private static final class InstanceHolder {
    static final ActiveSessionHolder_Factory INSTANCE = new ActiveSessionHolder_Factory();
  }
}
