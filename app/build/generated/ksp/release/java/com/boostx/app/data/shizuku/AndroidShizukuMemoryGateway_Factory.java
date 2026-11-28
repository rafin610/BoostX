package com.boostx.app.data.shizuku;

import android.content.Context;
import com.boostx.app.domain.repository.AppPreferencesRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineDispatcher;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata({
    "dagger.hilt.android.qualifiers.ApplicationContext",
    "com.boostx.app.data.di.IoDispatcher"
})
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
public final class AndroidShizukuMemoryGateway_Factory implements Factory<AndroidShizukuMemoryGateway> {
  private final Provider<Context> contextProvider;

  private final Provider<AppPreferencesRepository> preferencesRepositoryProvider;

  private final Provider<CoroutineDispatcher> ioDispatcherProvider;

  private AndroidShizukuMemoryGateway_Factory(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    this.contextProvider = contextProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
    this.ioDispatcherProvider = ioDispatcherProvider;
  }

  @Override
  public AndroidShizukuMemoryGateway get() {
    return newInstance(contextProvider.get(), preferencesRepositoryProvider.get(), ioDispatcherProvider.get());
  }

  public static AndroidShizukuMemoryGateway_Factory create(Provider<Context> contextProvider,
      Provider<AppPreferencesRepository> preferencesRepositoryProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    return new AndroidShizukuMemoryGateway_Factory(contextProvider, preferencesRepositoryProvider, ioDispatcherProvider);
  }

  public static AndroidShizukuMemoryGateway newInstance(Context context,
      AppPreferencesRepository preferencesRepository, CoroutineDispatcher ioDispatcher) {
    return new AndroidShizukuMemoryGateway(context, preferencesRepository, ioDispatcher);
  }
}
