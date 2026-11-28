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
public final class ToolsSystemSource_Factory implements Factory<ToolsSystemSource> {
  private final Provider<Context> contextProvider;

  private ToolsSystemSource_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ToolsSystemSource get() {
    return newInstance(contextProvider.get());
  }

  public static ToolsSystemSource_Factory create(Provider<Context> contextProvider) {
    return new ToolsSystemSource_Factory(contextProvider);
  }

  public static ToolsSystemSource newInstance(Context context) {
    return new ToolsSystemSource(context);
  }
}
