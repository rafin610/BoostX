package com.boostx.app;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.boostx.app.data.analytics.FirebaseAnalyticsTracker;
import com.boostx.app.data.di.CoroutinesModule_ProvideApplicationScopeFactory;
import com.boostx.app.data.di.CoroutinesModule_ProvideDefaultDispatcherFactory;
import com.boostx.app.data.di.CoroutinesModule_ProvideIoDispatcherFactory;
import com.boostx.app.data.di.DatabaseModule_ProvideBoostXDatabaseFactory;
import com.boostx.app.data.di.DatabaseModule_ProvideCleanupRunDaoFactory;
import com.boostx.app.data.di.DatabaseModule_ProvideGameDaoFactory;
import com.boostx.app.data.di.DatabaseModule_ProvideKeepAppDaoFactory;
import com.boostx.app.data.di.DatabaseModule_ProvideProfileDaoFactory;
import com.boostx.app.data.di.DatabaseModule_ProvideSessionDaoFactory;
import com.boostx.app.data.di.DatabaseModule_ProvideSessionMemorySampleDaoFactory;
import com.boostx.app.data.local.BoostXDatabase;
import com.boostx.app.data.local.dao.CleanupRunDao;
import com.boostx.app.data.local.dao.GameDao;
import com.boostx.app.data.local.dao.KeepAppDao;
import com.boostx.app.data.local.dao.ProfileDao;
import com.boostx.app.data.local.dao.SessionDao;
import com.boostx.app.data.local.dao.SessionMemorySampleDao;
import com.boostx.app.data.local.datastore.AppSettingsDataStore;
import com.boostx.app.data.repository.AppPreferencesRepositoryImpl;
import com.boostx.app.data.repository.DeviceTelemetryRepositoryImpl;
import com.boostx.app.data.repository.GameRepositoryImpl;
import com.boostx.app.data.repository.InstalledAppsRepositoryImpl;
import com.boostx.app.data.repository.MemoryRepositoryImpl;
import com.boostx.app.data.repository.ProfileRepositoryImpl;
import com.boostx.app.data.repository.SessionRepositoryImpl;
import com.boostx.app.data.shizuku.AndroidShizukuMemoryGateway;
import com.boostx.app.data.source.AndroidMemoryCleanupGateway;
import com.boostx.app.data.source.AndroidSystemSettingsController;
import com.boostx.app.data.source.AndroidUsageAccessChecker;
import com.boostx.app.data.source.AppIconSource;
import com.boostx.app.data.source.BatteryInfoSource;
import com.boostx.app.data.source.GameScannerSource;
import com.boostx.app.data.source.MemoryInfoSource;
import com.boostx.app.data.source.NetworkInfoSource;
import com.boostx.app.data.source.SystemTimeProvider;
import com.boostx.app.data.source.ThermalInfoSource;
import com.boostx.app.data.source.ToolsSystemSource;
import com.boostx.app.domain.usecase.GetInstalledAppsUseCase;
import com.boostx.app.domain.usecase.MemoryCleaner;
import com.boostx.app.domain.usecase.PrepareBoostSessionUseCase;
import com.boostx.app.domain.usecase.RestoreSystemSettingsUseCase;
import com.boostx.app.domain.usecase.ScanGamesUseCase;
import com.boostx.app.domain.usecase.TestConnectionUseCase;
import com.boostx.app.domain.usecase.ToggleLibraryGameUseCase;
import com.boostx.app.service.ActiveSessionHolder;
import com.boostx.app.service.BoostNotificationHelper;
import com.boostx.app.service.CaptureStateHolder;
import com.boostx.app.service.FloatingOverlayController;
import com.boostx.app.service.ForegroundAppDetector;
import com.boostx.app.service.ScreenCaptureService;
import com.boostx.app.service.ScreenCaptureService_MembersInjector;
import com.boostx.app.service.SessionMonitorService;
import com.boostx.app.service.SessionMonitorService_MembersInjector;
import com.boostx.app.ui.screens.boost.BoostViewModel;
import com.boostx.app.ui.screens.boost.BoostViewModel_HiltModules;
import com.boostx.app.ui.screens.boost.BoostViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.boost.BoostViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.boostx.app.ui.screens.library.LibraryViewModel;
import com.boostx.app.ui.screens.library.LibraryViewModel_HiltModules;
import com.boostx.app.ui.screens.library.LibraryViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.library.LibraryViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.boostx.app.ui.screens.memory.KeepAppsViewModel;
import com.boostx.app.ui.screens.memory.KeepAppsViewModel_HiltModules;
import com.boostx.app.ui.screens.memory.KeepAppsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.memory.KeepAppsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.boostx.app.ui.screens.memory.MemoryViewModel;
import com.boostx.app.ui.screens.memory.MemoryViewModel_HiltModules;
import com.boostx.app.ui.screens.memory.MemoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.memory.MemoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.boostx.app.ui.screens.onboarding.OnboardingViewModel;
import com.boostx.app.ui.screens.onboarding.OnboardingViewModel_HiltModules;
import com.boostx.app.ui.screens.onboarding.OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.onboarding.OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.boostx.app.ui.screens.profiles.ProfilesViewModel;
import com.boostx.app.ui.screens.profiles.ProfilesViewModel_HiltModules;
import com.boostx.app.ui.screens.profiles.ProfilesViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.profiles.ProfilesViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.boostx.app.ui.screens.stats.StatsViewModel;
import com.boostx.app.ui.screens.stats.StatsViewModel_HiltModules;
import com.boostx.app.ui.screens.stats.StatsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.stats.StatsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.boostx.app.ui.screens.tools.ToolsViewModel;
import com.boostx.app.ui.screens.tools.ToolsViewModel_HiltModules;
import com.boostx.app.ui.screens.tools.ToolsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.boostx.app.ui.screens.tools.ToolsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineScope;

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
public final class DaggerBoostXApp_HiltComponents_SingletonC {
  private DaggerBoostXApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public BoostXApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements BoostXApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public BoostXApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements BoostXApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public BoostXApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements BoostXApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public BoostXApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements BoostXApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public BoostXApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements BoostXApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public BoostXApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements BoostXApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public BoostXApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements BoostXApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public BoostXApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends BoostXApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends BoostXApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends BoostXApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends BoostXApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    ImmutableMap keySetMapOfClassOfObjectAndBooleanBuilder() {
      ImmutableMap.Builder mapBuilder = ImmutableMap.<String, Boolean>builderWithExpectedSize(8);
      mapBuilder.put(BoostViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, BoostViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(KeepAppsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, KeepAppsViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(LibraryViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, LibraryViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(MemoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MemoryViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, OnboardingViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(ProfilesViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ProfilesViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(StatsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, StatsViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(ToolsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ToolsViewModel_HiltModules.KeyModule.provide());
      return mapBuilder.build();
    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(keySetMapOfClassOfObjectAndBooleanBuilder());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @CanIgnoreReturnValue
    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectAnalyticsTracker(instance, singletonCImpl.firebaseAnalyticsTrackerProvider.get());
      MainActivity_MembersInjector.injectAppPreferencesRepository(instance, singletonCImpl.appPreferencesRepositoryImplProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends BoostXApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<BoostViewModel> boostViewModelProvider;

    Provider<KeepAppsViewModel> keepAppsViewModelProvider;

    Provider<LibraryViewModel> libraryViewModelProvider;

    Provider<MemoryViewModel> memoryViewModelProvider;

    Provider<OnboardingViewModel> onboardingViewModelProvider;

    Provider<ProfilesViewModel> profilesViewModelProvider;

    Provider<StatsViewModel> statsViewModelProvider;

    Provider<ToolsViewModel> toolsViewModelProvider;

    ViewModelCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    PrepareBoostSessionUseCase prepareBoostSessionUseCase() {
      return new PrepareBoostSessionUseCase(singletonCImpl.androidSystemSettingsControllerProvider.get(), singletonCImpl.memoryCleanerProvider.get(), singletonCImpl.appPreferencesRepositoryImplProvider.get());
    }

    ScanGamesUseCase scanGamesUseCase() {
      return new ScanGamesUseCase(singletonCImpl.gameRepositoryImplProvider.get(), singletonCImpl.profileRepositoryImplProvider.get(), singletonCImpl.installedAppsRepositoryImplProvider.get());
    }

    GetInstalledAppsUseCase getInstalledAppsUseCase() {
      return new GetInstalledAppsUseCase(singletonCImpl.installedAppsRepositoryImplProvider.get(), singletonCImpl.gameRepositoryImplProvider.get());
    }

    ToggleLibraryGameUseCase toggleLibraryGameUseCase() {
      return new ToggleLibraryGameUseCase(singletonCImpl.gameRepositoryImplProvider.get(), singletonCImpl.profileRepositoryImplProvider.get());
    }

    TestConnectionUseCase testConnectionUseCase() {
      return new TestConnectionUseCase(singletonCImpl.deviceTelemetryRepositoryImplProvider.get());
    }

    ImmutableMap hiltViewModelMapMapOfClassOfObjectAndProviderOfViewModelBuilder() {
      ImmutableMap.Builder mapBuilder = ImmutableMap.<String, javax.inject.Provider<ViewModel>>builderWithExpectedSize(8);
      mapBuilder.put(BoostViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (boostViewModelProvider)));
      mapBuilder.put(KeepAppsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (keepAppsViewModelProvider)));
      mapBuilder.put(LibraryViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (libraryViewModelProvider)));
      mapBuilder.put(MemoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (memoryViewModelProvider)));
      mapBuilder.put(OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (onboardingViewModelProvider)));
      mapBuilder.put(ProfilesViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (profilesViewModelProvider)));
      mapBuilder.put(StatsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (statsViewModelProvider)));
      mapBuilder.put(ToolsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (toolsViewModelProvider)));
      return mapBuilder.build();
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.boostViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.keepAppsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.libraryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.memoryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.onboardingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.profilesViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.statsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.toolsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(hiltViewModelMapMapOfClassOfObjectAndProviderOfViewModelBuilder());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<Class<?>, Object>of();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.boostx.app.ui.screens.boost.BoostViewModel
          return (T) new BoostViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.profileRepositoryImplProvider.get(), singletonCImpl.installedAppsRepositoryImplProvider.get(), viewModelCImpl.prepareBoostSessionUseCase(), singletonCImpl.restoreSystemSettingsUseCase(), singletonCImpl.activeSessionHolderProvider.get(), singletonCImpl.firebaseAnalyticsTrackerProvider.get());

          case 1: // com.boostx.app.ui.screens.memory.KeepAppsViewModel
          return (T) new KeepAppsViewModel(singletonCImpl.memoryRepositoryImplProvider.get(), singletonCImpl.androidMemoryCleanupGatewayProvider.get(), singletonCImpl.appIconSourceProvider.get(), singletonCImpl.firebaseAnalyticsTrackerProvider.get());

          case 2: // com.boostx.app.ui.screens.library.LibraryViewModel
          return (T) new LibraryViewModel(singletonCImpl.gameRepositoryImplProvider.get(), singletonCImpl.profileRepositoryImplProvider.get(), singletonCImpl.appPreferencesRepositoryImplProvider.get(), singletonCImpl.firebaseAnalyticsTrackerProvider.get(), singletonCImpl.deviceTelemetryRepositoryImplProvider.get(), singletonCImpl.memoryRepositoryImplProvider.get(), singletonCImpl.installedAppsRepositoryImplProvider.get(), viewModelCImpl.scanGamesUseCase(), viewModelCImpl.getInstalledAppsUseCase(), viewModelCImpl.toggleLibraryGameUseCase(), singletonCImpl.appIconSourceProvider.get());

          case 3: // com.boostx.app.ui.screens.memory.MemoryViewModel
          return (T) new MemoryViewModel(singletonCImpl.memoryRepositoryImplProvider.get(), singletonCImpl.profileRepositoryImplProvider.get(), singletonCImpl.appPreferencesRepositoryImplProvider.get(), singletonCImpl.memoryCleanerProvider.get(), singletonCImpl.androidShizukuMemoryGatewayProvider.get(), singletonCImpl.androidUsageAccessCheckerProvider.get(), singletonCImpl.appIconSourceProvider.get(), singletonCImpl.activeSessionHolderProvider.get(), singletonCImpl.firebaseAnalyticsTrackerProvider.get());

          case 4: // com.boostx.app.ui.screens.onboarding.OnboardingViewModel
          return (T) new OnboardingViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.appPreferencesRepositoryImplProvider.get(), singletonCImpl.firebaseAnalyticsTrackerProvider.get());

          case 5: // com.boostx.app.ui.screens.profiles.ProfilesViewModel
          return (T) new ProfilesViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.profileRepositoryImplProvider.get(), singletonCImpl.gameRepositoryImplProvider.get(), singletonCImpl.memoryRepositoryImplProvider.get(), singletonCImpl.appPreferencesRepositoryImplProvider.get(), viewModelCImpl.testConnectionUseCase(), singletonCImpl.firebaseAnalyticsTrackerProvider.get());

          case 6: // com.boostx.app.ui.screens.stats.StatsViewModel
          return (T) new StatsViewModel(singletonCImpl.sessionRepositoryImplProvider.get(), singletonCImpl.gameRepositoryImplProvider.get(), singletonCImpl.memoryRepositoryImplProvider.get(), singletonCImpl.appIconSourceProvider.get());

          case 7: // com.boostx.app.ui.screens.tools.ToolsViewModel
          return (T) new ToolsViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.gameRepositoryImplProvider.get(), singletonCImpl.profileRepositoryImplProvider.get(), singletonCImpl.appPreferencesRepositoryImplProvider.get(), singletonCImpl.firebaseAnalyticsTrackerProvider.get(), singletonCImpl.deviceTelemetryRepositoryImplProvider.get(), viewModelCImpl.testConnectionUseCase(), singletonCImpl.toolsSystemSourceProvider.get(), singletonCImpl.appIconSourceProvider.get(), singletonCImpl.captureStateHolderProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends BoostXApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends BoostXApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectScreenCaptureService(ScreenCaptureService screenCaptureService) {
      injectScreenCaptureService2(screenCaptureService);
    }

    @Override
    public void injectSessionMonitorService(SessionMonitorService sessionMonitorService) {
      injectSessionMonitorService2(sessionMonitorService);
    }

    @CanIgnoreReturnValue
    private ScreenCaptureService injectScreenCaptureService2(ScreenCaptureService instance) {
      ScreenCaptureService_MembersInjector.injectCaptureStateHolder(instance, singletonCImpl.captureStateHolderProvider.get());
      ScreenCaptureService_MembersInjector.injectAnalyticsTracker(instance, singletonCImpl.firebaseAnalyticsTrackerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private SessionMonitorService injectSessionMonitorService2(SessionMonitorService instance2) {
      SessionMonitorService_MembersInjector.injectProfileRepository(instance2, singletonCImpl.profileRepositoryImplProvider.get());
      SessionMonitorService_MembersInjector.injectSessionRepository(instance2, singletonCImpl.sessionRepositoryImplProvider.get());
      SessionMonitorService_MembersInjector.injectPreferencesRepository(instance2, singletonCImpl.appPreferencesRepositoryImplProvider.get());
      SessionMonitorService_MembersInjector.injectTelemetryRepository(instance2, singletonCImpl.deviceTelemetryRepositoryImplProvider.get());
      SessionMonitorService_MembersInjector.injectRestoreSystemSettingsUseCase(instance2, singletonCImpl.restoreSystemSettingsUseCase());
      SessionMonitorService_MembersInjector.injectActiveSessionHolder(instance2, singletonCImpl.activeSessionHolderProvider.get());
      SessionMonitorService_MembersInjector.injectNotificationHelper(instance2, singletonCImpl.boostNotificationHelperProvider.get());
      SessionMonitorService_MembersInjector.injectForegroundAppDetector(instance2, singletonCImpl.foregroundAppDetectorProvider.get());
      SessionMonitorService_MembersInjector.injectFloatingOverlayController(instance2, singletonCImpl.floatingOverlayControllerProvider.get());
      SessionMonitorService_MembersInjector.injectAppIconSource(instance2, singletonCImpl.appIconSourceProvider.get());
      SessionMonitorService_MembersInjector.injectMemoryRepository(instance2, singletonCImpl.memoryRepositoryImplProvider.get());
      SessionMonitorService_MembersInjector.injectMemoryCleaner(instance2, singletonCImpl.memoryCleanerProvider.get());
      SessionMonitorService_MembersInjector.injectAnalyticsTracker(instance2, singletonCImpl.firebaseAnalyticsTrackerProvider.get());
      return instance2;
    }
  }

  private static final class SingletonCImpl extends BoostXApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    Provider<BoostXDatabase> provideBoostXDatabaseProvider;

    Provider<ProfileRepositoryImpl> profileRepositoryImplProvider;

    Provider<AppSettingsDataStore> appSettingsDataStoreProvider;

    Provider<AppPreferencesRepositoryImpl> appPreferencesRepositoryImplProvider;

    Provider<AndroidSystemSettingsController> androidSystemSettingsControllerProvider;

    Provider<AppIconSource> appIconSourceProvider;

    Provider<MemoryInfoSource> memoryInfoSourceProvider;

    Provider<CoroutineScope> provideApplicationScopeProvider;

    Provider<MemoryRepositoryImpl> memoryRepositoryImplProvider;

    Provider<FirebaseAnalyticsTracker> firebaseAnalyticsTrackerProvider;

    Provider<GameScannerSource> gameScannerSourceProvider;

    Provider<InstalledAppsRepositoryImpl> installedAppsRepositoryImplProvider;

    Provider<ForegroundAppDetector> foregroundAppDetectorProvider;

    Provider<AndroidMemoryCleanupGateway> androidMemoryCleanupGatewayProvider;

    Provider<AndroidShizukuMemoryGateway> androidShizukuMemoryGatewayProvider;

    Provider<SystemTimeProvider> systemTimeProvider;

    Provider<MemoryCleaner> memoryCleanerProvider;

    Provider<ActiveSessionHolder> activeSessionHolderProvider;

    Provider<GameRepositoryImpl> gameRepositoryImplProvider;

    Provider<BatteryInfoSource> batteryInfoSourceProvider;

    Provider<ThermalInfoSource> thermalInfoSourceProvider;

    Provider<NetworkInfoSource> networkInfoSourceProvider;

    Provider<DeviceTelemetryRepositoryImpl> deviceTelemetryRepositoryImplProvider;

    Provider<AndroidUsageAccessChecker> androidUsageAccessCheckerProvider;

    Provider<SessionRepositoryImpl> sessionRepositoryImplProvider;

    Provider<ToolsSystemSource> toolsSystemSourceProvider;

    Provider<CaptureStateHolder> captureStateHolderProvider;

    Provider<BoostNotificationHelper> boostNotificationHelperProvider;

    Provider<FloatingOverlayController> floatingOverlayControllerProvider;

    SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);
      initialize2(applicationContextModuleParam);

    }

    ProfileDao profileDao() {
      return DatabaseModule_ProvideProfileDaoFactory.provideProfileDao(provideBoostXDatabaseProvider.get());
    }

    GameDao gameDao() {
      return DatabaseModule_ProvideGameDaoFactory.provideGameDao(provideBoostXDatabaseProvider.get());
    }

    RestoreSystemSettingsUseCase restoreSystemSettingsUseCase() {
      return new RestoreSystemSettingsUseCase(androidSystemSettingsControllerProvider.get());
    }

    CleanupRunDao cleanupRunDao() {
      return DatabaseModule_ProvideCleanupRunDaoFactory.provideCleanupRunDao(provideBoostXDatabaseProvider.get());
    }

    KeepAppDao keepAppDao() {
      return DatabaseModule_ProvideKeepAppDaoFactory.provideKeepAppDao(provideBoostXDatabaseProvider.get());
    }

    SessionMemorySampleDao sessionMemorySampleDao() {
      return DatabaseModule_ProvideSessionMemorySampleDaoFactory.provideSessionMemorySampleDao(provideBoostXDatabaseProvider.get());
    }

    SessionDao sessionDao() {
      return DatabaseModule_ProvideSessionDaoFactory.provideSessionDao(provideBoostXDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideBoostXDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<BoostXDatabase>(singletonCImpl, 1));
      this.profileRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<ProfileRepositoryImpl>(singletonCImpl, 0));
      this.appSettingsDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<AppSettingsDataStore>(singletonCImpl, 4));
      this.appPreferencesRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<AppPreferencesRepositoryImpl>(singletonCImpl, 3));
      this.androidSystemSettingsControllerProvider = DoubleCheck.provider(new SwitchingProvider<AndroidSystemSettingsController>(singletonCImpl, 2));
      this.appIconSourceProvider = DoubleCheck.provider(new SwitchingProvider<AppIconSource>(singletonCImpl, 5));
      this.memoryInfoSourceProvider = DoubleCheck.provider(new SwitchingProvider<MemoryInfoSource>(singletonCImpl, 7));
      this.provideApplicationScopeProvider = DoubleCheck.provider(new SwitchingProvider<CoroutineScope>(singletonCImpl, 8));
      this.memoryRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<MemoryRepositoryImpl>(singletonCImpl, 6));
      this.firebaseAnalyticsTrackerProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseAnalyticsTracker>(singletonCImpl, 9));
      this.gameScannerSourceProvider = DoubleCheck.provider(new SwitchingProvider<GameScannerSource>(singletonCImpl, 11));
      this.installedAppsRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<InstalledAppsRepositoryImpl>(singletonCImpl, 10));
      this.foregroundAppDetectorProvider = DoubleCheck.provider(new SwitchingProvider<ForegroundAppDetector>(singletonCImpl, 14));
      this.androidMemoryCleanupGatewayProvider = DoubleCheck.provider(new SwitchingProvider<AndroidMemoryCleanupGateway>(singletonCImpl, 13));
      this.androidShizukuMemoryGatewayProvider = DoubleCheck.provider(new SwitchingProvider<AndroidShizukuMemoryGateway>(singletonCImpl, 15));
      this.systemTimeProvider = DoubleCheck.provider(new SwitchingProvider<SystemTimeProvider>(singletonCImpl, 16));
      this.memoryCleanerProvider = DoubleCheck.provider(new SwitchingProvider<MemoryCleaner>(singletonCImpl, 12));
      this.activeSessionHolderProvider = DoubleCheck.provider(new SwitchingProvider<ActiveSessionHolder>(singletonCImpl, 17));
      this.gameRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<GameRepositoryImpl>(singletonCImpl, 18));
      this.batteryInfoSourceProvider = DoubleCheck.provider(new SwitchingProvider<BatteryInfoSource>(singletonCImpl, 20));
      this.thermalInfoSourceProvider = DoubleCheck.provider(new SwitchingProvider<ThermalInfoSource>(singletonCImpl, 21));
      this.networkInfoSourceProvider = DoubleCheck.provider(new SwitchingProvider<NetworkInfoSource>(singletonCImpl, 22));
      this.deviceTelemetryRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<DeviceTelemetryRepositoryImpl>(singletonCImpl, 19));
      this.androidUsageAccessCheckerProvider = DoubleCheck.provider(new SwitchingProvider<AndroidUsageAccessChecker>(singletonCImpl, 23));
      this.sessionRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<SessionRepositoryImpl>(singletonCImpl, 24));
    }

    @SuppressWarnings("unchecked")
    private void initialize2(final ApplicationContextModule applicationContextModuleParam) {
      this.toolsSystemSourceProvider = DoubleCheck.provider(new SwitchingProvider<ToolsSystemSource>(singletonCImpl, 25));
      this.captureStateHolderProvider = DoubleCheck.provider(new SwitchingProvider<CaptureStateHolder>(singletonCImpl, 26));
      this.boostNotificationHelperProvider = DoubleCheck.provider(new SwitchingProvider<BoostNotificationHelper>(singletonCImpl, 27));
      this.floatingOverlayControllerProvider = DoubleCheck.provider(new SwitchingProvider<FloatingOverlayController>(singletonCImpl, 28));
    }

    @Override
    public void injectBoostXApp(BoostXApp boostXApp) {
      injectBoostXApp2(boostXApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    @CanIgnoreReturnValue
    private BoostXApp injectBoostXApp2(BoostXApp instance) {
      BoostXApp_MembersInjector.injectProfileRepository(instance, profileRepositoryImplProvider.get());
      BoostXApp_MembersInjector.injectRestoreSystemSettingsUseCase(instance, restoreSystemSettingsUseCase());
      BoostXApp_MembersInjector.injectAppIconSource(instance, appIconSourceProvider.get());
      BoostXApp_MembersInjector.injectMemoryRepository(instance, memoryRepositoryImplProvider.get());
      BoostXApp_MembersInjector.injectAppPreferencesRepository(instance, appPreferencesRepositoryImplProvider.get());
      BoostXApp_MembersInjector.injectAnalyticsTracker(instance, firebaseAnalyticsTrackerProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.boostx.app.data.repository.ProfileRepositoryImpl
          return (T) new ProfileRepositoryImpl(singletonCImpl.provideBoostXDatabaseProvider.get(), singletonCImpl.profileDao(), singletonCImpl.gameDao());

          case 1: // com.boostx.app.data.local.BoostXDatabase
          return (T) DatabaseModule_ProvideBoostXDatabaseFactory.provideBoostXDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 2: // com.boostx.app.data.source.AndroidSystemSettingsController
          return (T) new AndroidSystemSettingsController(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.appPreferencesRepositoryImplProvider.get());

          case 3: // com.boostx.app.data.repository.AppPreferencesRepositoryImpl
          return (T) new AppPreferencesRepositoryImpl(singletonCImpl.appSettingsDataStoreProvider.get());

          case 4: // com.boostx.app.data.local.datastore.AppSettingsDataStore
          return (T) new AppSettingsDataStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 5: // com.boostx.app.data.source.AppIconSource
          return (T) new AppIconSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 6: // com.boostx.app.data.repository.MemoryRepositoryImpl
          return (T) new MemoryRepositoryImpl(singletonCImpl.memoryInfoSourceProvider.get(), singletonCImpl.cleanupRunDao(), singletonCImpl.keepAppDao(), singletonCImpl.sessionMemorySampleDao(), singletonCImpl.appSettingsDataStoreProvider.get(), singletonCImpl.provideApplicationScopeProvider.get(), CoroutinesModule_ProvideIoDispatcherFactory.provideIoDispatcher());

          case 7: // com.boostx.app.data.source.MemoryInfoSource
          return (T) new MemoryInfoSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 8: // @com.boostx.app.data.di.ApplicationScope kotlinx.coroutines.CoroutineScope
          return (T) CoroutinesModule_ProvideApplicationScopeFactory.provideApplicationScope();

          case 9: // com.boostx.app.data.analytics.FirebaseAnalyticsTracker
          return (T) new FirebaseAnalyticsTracker(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 10: // com.boostx.app.data.repository.InstalledAppsRepositoryImpl
          return (T) new InstalledAppsRepositoryImpl(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.gameScannerSourceProvider.get());

          case 11: // com.boostx.app.data.source.GameScannerSource
          return (T) new GameScannerSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 12: // com.boostx.app.domain.usecase.MemoryCleaner
          return (T) new MemoryCleaner(singletonCImpl.memoryRepositoryImplProvider.get(), singletonCImpl.androidMemoryCleanupGatewayProvider.get(), singletonCImpl.androidShizukuMemoryGatewayProvider.get(), singletonCImpl.systemTimeProvider.get(), CoroutinesModule_ProvideDefaultDispatcherFactory.provideDefaultDispatcher(), singletonCImpl.firebaseAnalyticsTrackerProvider.get());

          case 13: // com.boostx.app.data.source.AndroidMemoryCleanupGateway
          return (T) new AndroidMemoryCleanupGateway(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.foregroundAppDetectorProvider.get());

          case 14: // com.boostx.app.service.ForegroundAppDetector
          return (T) new ForegroundAppDetector(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 15: // com.boostx.app.data.shizuku.AndroidShizukuMemoryGateway
          return (T) new AndroidShizukuMemoryGateway(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.appPreferencesRepositoryImplProvider.get(), CoroutinesModule_ProvideIoDispatcherFactory.provideIoDispatcher());

          case 16: // com.boostx.app.data.source.SystemTimeProvider
          return (T) new SystemTimeProvider();

          case 17: // com.boostx.app.service.ActiveSessionHolder
          return (T) new ActiveSessionHolder();

          case 18: // com.boostx.app.data.repository.GameRepositoryImpl
          return (T) new GameRepositoryImpl(singletonCImpl.provideBoostXDatabaseProvider.get(), singletonCImpl.gameDao());

          case 19: // com.boostx.app.data.repository.DeviceTelemetryRepositoryImpl
          return (T) new DeviceTelemetryRepositoryImpl(singletonCImpl.memoryInfoSourceProvider.get(), singletonCImpl.batteryInfoSourceProvider.get(), singletonCImpl.thermalInfoSourceProvider.get(), singletonCImpl.networkInfoSourceProvider.get());

          case 20: // com.boostx.app.data.source.BatteryInfoSource
          return (T) new BatteryInfoSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 21: // com.boostx.app.data.source.ThermalInfoSource
          return (T) new ThermalInfoSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.batteryInfoSourceProvider.get());

          case 22: // com.boostx.app.data.source.NetworkInfoSource
          return (T) new NetworkInfoSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 23: // com.boostx.app.data.source.AndroidUsageAccessChecker
          return (T) new AndroidUsageAccessChecker(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 24: // com.boostx.app.data.repository.SessionRepositoryImpl
          return (T) new SessionRepositoryImpl(singletonCImpl.provideBoostXDatabaseProvider.get(), singletonCImpl.sessionDao(), singletonCImpl.gameDao());

          case 25: // com.boostx.app.data.source.ToolsSystemSource
          return (T) new ToolsSystemSource(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 26: // com.boostx.app.service.CaptureStateHolder
          return (T) new CaptureStateHolder();

          case 27: // com.boostx.app.service.BoostNotificationHelper
          return (T) new BoostNotificationHelper(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 28: // com.boostx.app.service.FloatingOverlayController
          return (T) new FloatingOverlayController(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.activeSessionHolderProvider.get(), singletonCImpl.captureStateHolderProvider.get(), singletonCImpl.appPreferencesRepositoryImplProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
