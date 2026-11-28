package com.boostx.app.data.repository;

import com.boostx.app.data.local.dao.CleanupRunDao;
import com.boostx.app.data.local.dao.KeepAppDao;
import com.boostx.app.data.local.dao.SessionMemorySampleDao;
import com.boostx.app.data.local.datastore.KeepListSeedStore;
import com.boostx.app.data.source.MemoryDataSource;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.CoroutineScope;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata({
    "com.boostx.app.data.di.ApplicationScope",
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
public final class MemoryRepositoryImpl_Factory implements Factory<MemoryRepositoryImpl> {
  private final Provider<MemoryDataSource> memoryDataSourceProvider;

  private final Provider<CleanupRunDao> cleanupRunDaoProvider;

  private final Provider<KeepAppDao> keepAppDaoProvider;

  private final Provider<SessionMemorySampleDao> sessionMemorySampleDaoProvider;

  private final Provider<KeepListSeedStore> keepListSeedStoreProvider;

  private final Provider<CoroutineScope> samplingScopeProvider;

  private final Provider<CoroutineDispatcher> ioDispatcherProvider;

  private MemoryRepositoryImpl_Factory(Provider<MemoryDataSource> memoryDataSourceProvider,
      Provider<CleanupRunDao> cleanupRunDaoProvider, Provider<KeepAppDao> keepAppDaoProvider,
      Provider<SessionMemorySampleDao> sessionMemorySampleDaoProvider,
      Provider<KeepListSeedStore> keepListSeedStoreProvider,
      Provider<CoroutineScope> samplingScopeProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    this.memoryDataSourceProvider = memoryDataSourceProvider;
    this.cleanupRunDaoProvider = cleanupRunDaoProvider;
    this.keepAppDaoProvider = keepAppDaoProvider;
    this.sessionMemorySampleDaoProvider = sessionMemorySampleDaoProvider;
    this.keepListSeedStoreProvider = keepListSeedStoreProvider;
    this.samplingScopeProvider = samplingScopeProvider;
    this.ioDispatcherProvider = ioDispatcherProvider;
  }

  @Override
  public MemoryRepositoryImpl get() {
    return newInstance(memoryDataSourceProvider.get(), cleanupRunDaoProvider.get(), keepAppDaoProvider.get(), sessionMemorySampleDaoProvider.get(), keepListSeedStoreProvider.get(), samplingScopeProvider.get(), ioDispatcherProvider.get());
  }

  public static MemoryRepositoryImpl_Factory create(
      Provider<MemoryDataSource> memoryDataSourceProvider,
      Provider<CleanupRunDao> cleanupRunDaoProvider, Provider<KeepAppDao> keepAppDaoProvider,
      Provider<SessionMemorySampleDao> sessionMemorySampleDaoProvider,
      Provider<KeepListSeedStore> keepListSeedStoreProvider,
      Provider<CoroutineScope> samplingScopeProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    return new MemoryRepositoryImpl_Factory(memoryDataSourceProvider, cleanupRunDaoProvider, keepAppDaoProvider, sessionMemorySampleDaoProvider, keepListSeedStoreProvider, samplingScopeProvider, ioDispatcherProvider);
  }

  public static MemoryRepositoryImpl newInstance(MemoryDataSource memoryDataSource,
      CleanupRunDao cleanupRunDao, KeepAppDao keepAppDao,
      SessionMemorySampleDao sessionMemorySampleDao, KeepListSeedStore keepListSeedStore,
      CoroutineScope samplingScope, CoroutineDispatcher ioDispatcher) {
    return new MemoryRepositoryImpl(memoryDataSource, cleanupRunDao, keepAppDao, sessionMemorySampleDao, keepListSeedStore, samplingScope, ioDispatcher);
  }
}
