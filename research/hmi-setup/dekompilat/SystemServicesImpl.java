/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.ASLPropertyManager
 *  de.vw.mib.asl.api.globalsetupwizard.ASLGlobalSetupWizardFactory
 *  de.vw.mib.asl.api.globalsetupwizard.wizard.WizardService
 *  de.vw.mib.asl.api.online.ASLOnlineCoreServices
 *  de.vw.mib.asl.api.online.ASLOnlineFactory
 *  de.vw.mib.asl.api.system.content.ContentIdValidator
 *  de.vw.mib.asl.api.system.content.StageContentRequestProcessor
 *  de.vw.mib.asl.api.system.contentprocessor.ContentProcessorManager
 *  de.vw.mib.asl.api.system.daynight.DayNightService
 *  de.vw.mib.asl.api.system.emergency.EmergencyAnnouncementService
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetService
 *  de.vw.mib.asl.api.system.input.UserInteractionLockService
 *  de.vw.mib.asl.api.system.powerstate.ClampSignalService
 *  de.vw.mib.asl.api.system.systemstate.SystemStateService
 *  de.vw.mib.asl.api.system.valetparking.ValetParkingService
 *  de.vw.mib.asl.api.testmode.ASLTestmodeFactory
 *  de.vw.mib.asl.api.testmode.valetparking.ValetParkingTestmodeService
 *  de.vw.mib.asl.framework.api.diagnosis.ASLDiagnosisAPI
 *  de.vw.mib.asl.framework.api.diagnosis.ASLDiagnosisFactory
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxyAdapterFactory
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory
 *  de.vw.mib.asl.framework.api.framework.ASLFrameworkAPI
 *  de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory
 *  de.vw.mib.asl.framework.api.framework.Services
 *  de.vw.mib.asl.framework.api.persistence.ASLPersistenceFactory
 *  de.vw.mib.asl.framework.api.persistence.AslPersistenceSyncApi
 *  de.vw.mib.asl.framework.api.persistence.IPersistableEarlyData
 *  de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rAPI
 *  de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory
 *  de.vw.mib.asl.internal.impl.system.SystemServicesOsgiUtil
 *  de.vw.mib.asl.internal.impl.system.clock.DateTimeServiceImpl
 *  de.vw.mib.asl.internal.impl.system.clock.PropagatingDateTimeService
 *  de.vw.mib.asl.internal.impl.system.content.ContentIdValidatorImpl
 *  de.vw.mib.asl.internal.impl.system.content.StageContentRequestProcessorImpl
 *  de.vw.mib.asl.internal.impl.system.factoryreset.FactoryResetServiceFactory
 *  de.vw.mib.asl.internal.impl.system.powerstate.ClampSignalServiceImpl
 *  de.vw.mib.asl.internal.impl.system.powerstate.PowerStateServiceImpl
 *  de.vw.mib.asl.internal.impl.system.powerstate.PropagatingPowerStateService
 *  de.vw.mib.asl.systemearly.persistence.SystemEarlyPersistenceService
 *  de.vw.mib.asl.systemearly.persistence.SystemEarlyPersistenceServiceImpl
 *  de.vw.mib.cio.CioDictionary
 *  de.vw.mib.cio.CioDispatcher
 *  de.vw.mib.cio.CioFactory
 *  de.vw.mib.configuration.ConfigurationManagerAsyncValueSetterService
 *  de.vw.mib.configuration.ConfigurationManagerDiag
 *  de.vw.mib.event.dispatcher.SystemEventDispatcher
 *  de.vw.mib.genericevents.EventDispatcherHSM
 *  de.vw.mib.genericevents.EventFactory
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.ServiceRegister
 *  de.vw.mib.genericevents.ThreadSwitchingTarget
 *  de.vw.mib.log4mib.Logger
 *  de.vw.mib.threads.AsyncServiceFactory
 *  de.vw.mib.timer.TimerManager
 *  org.osgi.framework.BundleContext
 *  org.osgi.framework.ServiceReference
 */
package de.vw.mib.asl.internal.impl.system;

import de.vw.mib.asl.ASLPropertyManager;
import de.vw.mib.asl.api.car.ASLCarFactory;
import de.vw.mib.asl.api.car.parking.ASLParkingAPI;
import de.vw.mib.asl.api.car.pso.PersonalizationService;
import de.vw.mib.asl.api.car.vehicle.ASLCarVehicleAPI;
import de.vw.mib.asl.api.globalsetupwizard.ASLGlobalSetupWizardFactory;
import de.vw.mib.asl.api.globalsetupwizard.wizard.WizardService;
import de.vw.mib.asl.api.online.ASLOnlineCoreServices;
import de.vw.mib.asl.api.online.ASLOnlineFactory;
import de.vw.mib.asl.api.system.content.ContentIdValidator;
import de.vw.mib.asl.api.system.content.StageContentRequestProcessor;
import de.vw.mib.asl.api.system.contentprocessor.ContentProcessorManager;
import de.vw.mib.asl.api.system.daynight.DayNightService;
import de.vw.mib.asl.api.system.emergency.EmergencyAnnouncementService;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetService;
import de.vw.mib.asl.api.system.input.UserInteractionLockService;
import de.vw.mib.asl.api.system.powerstate.ClampSignalService;
import de.vw.mib.asl.api.system.systemstate.SystemStateService;
import de.vw.mib.asl.api.system.valetparking.ValetParkingService;
import de.vw.mib.asl.api.testmode.ASLTestmodeFactory;
import de.vw.mib.asl.api.testmode.valetparking.ValetParkingTestmodeService;
import de.vw.mib.asl.framework.api.diagnosis.ASLDiagnosisAPI;
import de.vw.mib.asl.framework.api.diagnosis.ASLDiagnosisFactory;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxyAdapterFactory;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory;
import de.vw.mib.asl.framework.api.framework.ASLFrameworkAPI;
import de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory;
import de.vw.mib.asl.framework.api.framework.Services;
import de.vw.mib.asl.framework.api.persistence.ASLPersistenceFactory;
import de.vw.mib.asl.framework.api.persistence.AslPersistenceSyncApi;
import de.vw.mib.asl.framework.api.persistence.IPersistableEarlyData;
import de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rAPI;
import de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory;
import de.vw.mib.asl.internal.impl.system.SystemServicesOsgiUtil;
import de.vw.mib.asl.internal.impl.system.clock.DateTimeServiceImpl;
import de.vw.mib.asl.internal.impl.system.clock.PropagatingDateTimeService;
import de.vw.mib.asl.internal.impl.system.content.ContentIdValidatorImpl;
import de.vw.mib.asl.internal.impl.system.content.StageContentRequestProcessorImpl;
import de.vw.mib.asl.internal.impl.system.factoryreset.FactoryResetServiceFactory;
import de.vw.mib.asl.internal.impl.system.powerstate.ClampSignalServiceImpl;
import de.vw.mib.asl.internal.impl.system.powerstate.PowerStateServiceImpl;
import de.vw.mib.asl.internal.impl.system.powerstate.PropagatingPowerStateService;
import de.vw.mib.asl.internal.system.AslTargetSystemProximity;
import de.vw.mib.asl.internal.system.SystemAccessor;
import de.vw.mib.asl.internal.system.SystemData;
import de.vw.mib.asl.internal.system.SystemServices;
import de.vw.mib.asl.internal.system.abtfeatures.AbtFeatureServiceImpl;
import de.vw.mib.asl.internal.system.daynight.DayNightServiceImpl;
import de.vw.mib.asl.internal.system.emergency.EmergencyAnnouncementServiceImpl;
import de.vw.mib.asl.internal.system.has.SystemHasBridge;
import de.vw.mib.asl.internal.system.has.SystemHasBridgeImpl;
import de.vw.mib.asl.internal.system.input.UserInteractionLockServiceImpl;
import de.vw.mib.asl.internal.system.input.gesture.PropagatingSpaceGestureService;
import de.vw.mib.asl.internal.system.input.gesture.SpaceGestureServiceImpl;
import de.vw.mib.asl.internal.system.keypanel.lock.KeyLockManager;
import de.vw.mib.asl.internal.system.persistence.PersistedBooleanCallback;
import de.vw.mib.asl.internal.system.persistence.PersistenceDefaults;
import de.vw.mib.asl.internal.system.processor.ContentProcessorManagerFactory;
import de.vw.mib.asl.internal.system.processor.manager.ClockManager;
import de.vw.mib.asl.internal.system.processor.manager.MenuManager;
import de.vw.mib.asl.internal.system.processor.stage.StageContentProcessor;
import de.vw.mib.asl.internal.system.processor.stage.StageContentRequestAdmin;
import de.vw.mib.asl.internal.system.processor.stage.StageContentRequestAdminImpl;
import de.vw.mib.asl.internal.system.proximity.ProximityServiceFactory;
import de.vw.mib.asl.internal.system.proximity.ProximityServiceImpl;
import de.vw.mib.asl.internal.system.util.SystemKeyUtil;
import de.vw.mib.asl.internal.system.valetparking.ValetParkingServiceFactory;
import de.vw.mib.asl.systemcommon.persistence.AbtFeatures;
import de.vw.mib.asl.systemcommon.persistence.SystemCommon;
import de.vw.mib.asl.systemcommon.persistence.SystemCommonPersistenceService;
import de.vw.mib.asl.systemcommon.persistence.SystemCommonPersistenceServiceImpl;
import de.vw.mib.asl.systemearly.persistence.SystemEarlyPersistenceService;
import de.vw.mib.asl.systemearly.persistence.SystemEarlyPersistenceServiceImpl;
import de.vw.mib.cio.CioDictionary;
import de.vw.mib.cio.CioDispatcher;
import de.vw.mib.cio.CioFactory;
import de.vw.mib.configuration.ConfigurationManagerAsyncValueSetterService;
import de.vw.mib.configuration.ConfigurationManagerDiag;
import de.vw.mib.event.dispatcher.SystemEventDispatcher;
import de.vw.mib.genericevents.EventDispatcherHSM;
import de.vw.mib.genericevents.EventFactory;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.ServiceRegister;
import de.vw.mib.genericevents.ThreadSwitchingTarget;
import de.vw.mib.log4mib.Logger;
import de.vw.mib.threads.AsyncServiceFactory;
import de.vw.mib.timer.TimerManager;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;

public class SystemServicesImpl
implements SystemServices {
    private final EventFactory eventFactory;
    private final ConfigurationManagerDiag configManagerDiag;
    private final SystemEventDispatcher systemEventDispatcher;
    private final AslPersistenceSyncApi persistenceSyncApi;
    private final ASLPropertyManager aslPropertyManager;
    private final DSIProxy dsiProxy;
    private final ServiceRegister serviceRegister;
    private final Logger asl1Logger;
    private final Logger asl2Logger;
    private final IPersistableEarlyData persistableEarlyData;
    private final ThreadSwitchingTarget aslThreadSwitcher;
    private final TimerManager timerManager;
    private final PropagatingPowerStateService powerStateService;
    private final DSIProxyAdapterFactory dsiProxyAdapterFactory;
    private final ASLStartupv7rAPI aslStartupv7rAPI;
    private final PersonalizationService personalizationService;
    private AsyncServiceFactory asyncServiceFactory;
    private final ASLCarVehicleAPI aslCarVehicleApi;
    private final SystemCommonPersistenceService systemCommonPersistenceService;
    private final KeyLockManager keyLockManager;
    private final ValetParkingTestmodeService valetParkingTestmodeService;
    private final EventDispatcherHSM eventDispatcher;
    private final ASLOnlineCoreServices onlineCoreServices;
    private final ASLParkingAPI parkingAPI;
    private final ASLDiagnosisAPI aslDiagnosisApi;
    private SystemEarlyPersistenceService systemEarlyPersistenceService;
    private CioDictionary cioDictionary;
    private CioDispatcher cioDispatcher;
    private ValetParkingService valetParkingService;
    private GenericEvents genericEvents;
    private AbtFeatureServiceImpl abtFeatureServiceImpl;
    private SystemStateService systemStateService;
    private FactoryResetService factoryResetService;
    private ProximityServiceImpl proximityService;
    private ClockManager standByClockManager;
    private ClockManager displayOffClockManager;
    private CioFactory cioFactory;
    private WizardService wizardService;
    private PropagatingDateTimeService dateTimeService;
    private DayNightService dayNightService;
    private PropagatingSpaceGestureService gestureService;
    private ClampSignalService clampSignalService;
    private UserInteractionLockService userInteractionLockService;
    private ConfigurationManagerAsyncValueSetterService asyncValueSetterService;
    private ContentProcessorManager contentProcessorManager;
    private EmergencyAnnouncementService eaService;
    private MenuManager menuManager;
    private StageContentProcessor stageContentProcessor;
    private StageContentRequestProcessor stageContentRequestProcessor;
    private StageContentRequestAdmin stageContentRequestAdmin;
    private ContentIdValidatorImpl contentIdValidator;
    static Class class$de$vw$mib$cio$CioDispatcher;
    static Class class$de$vw$mib$cio$CioDictionary;
    static Class class$de$vw$mib$cio$CioFactory;
    static Class class$de$vw$mib$configuration$ConfigurationManagerAsyncValueSetterService;

    SystemServicesImpl() {
        ASLFrameworkAPI aSLFrameworkAPI = ASLFrameworkFactory.getASLFrameworkAPI();
        Services services = aSLFrameworkAPI.getServices();
        this.eventFactory = services.getEventFactory();
        this.configManagerDiag = services.getConfigurationManagerDiag();
        this.systemEventDispatcher = services.getSystemEventDispatcher();
        this.aslPropertyManager = services.getASLPropertyManager();
        this.aslThreadSwitcher = services.getASLThreadSwitch();
        this.persistenceSyncApi = ASLPersistenceFactory.getPersistenceApi().getPersistenceSyncApi();
        this.dsiProxy = DSIProxyFactory.getDSIProxyAPI().getDSIProxy();
        this.dsiProxyAdapterFactory = this.dsiProxy.getAdapterFactory();
        this.asl1Logger = aSLFrameworkAPI.getASLLogger();
        this.asl2Logger = aSLFrameworkAPI.getASL2Logger();
        this.serviceRegister = services.getGenericEvents().getServiceRegister();
        this.persistableEarlyData = ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData();
        this.timerManager = services.getTimerManager();
        this.powerStateService = new PowerStateServiceImpl();
        this.aslStartupv7rAPI = ASLStartupv7rFactory.getStartupv7rApi();
        this.genericEvents = services.getGenericEvents();
        this.personalizationService = ASLCarFactory.getCarApi().getCarPersonalizationService();
        this.asyncServiceFactory = null;
        this.aslCarVehicleApi = ASLCarFactory.getCarApi().getCarVehicleAPI();
        this.valetParkingTestmodeService = ASLTestmodeFactory.getTestmodeApi().getTestmodeValetParkingService();
        this.systemEarlyPersistenceService = SystemEarlyPersistenceServiceImpl.getInstance();
        this.systemCommonPersistenceService = SystemCommonPersistenceServiceImpl.getInstance();
        this.keyLockManager = new KeyLockManager(this.asl1Logger);
        this.eventDispatcher = this.genericEvents.getEventDispatcher();
        this.onlineCoreServices = ASLOnlineFactory.getOnlineCoreServices();
        this.parkingAPI = ASLCarFactory.getParkingApi();
        this.dateTimeService = new DateTimeServiceImpl();
        this.gestureService = new SpaceGestureServiceImpl();
        this.aslDiagnosisApi = ASLDiagnosisFactory.getDiagnosisApi();
    }

    public ServiceRegister getServiceRegister() {
        return this.serviceRegister;
    }

    public Logger getAsl1Logger() {
        return this.asl1Logger;
    }

    public IPersistableEarlyData getPersistableEarlyData() {
        return this.persistableEarlyData;
    }

    public EventFactory getEventFactory() {
        return this.eventFactory;
    }

    public ConfigurationManagerDiag getConfigManagerDiag() {
        return this.configManagerDiag;
    }

    public SystemEventDispatcher getSystemEventDispatcher() {
        return this.systemEventDispatcher;
    }

    public AslPersistenceSyncApi getPersistence() {
        return this.persistenceSyncApi;
    }

    public ASLPropertyManager getPropertyManager() {
        return this.aslPropertyManager;
    }

    public DSIProxy getDsiProxy() {
        return this.dsiProxy;
    }

    public AslTargetSystemProximity getProximityTarget() {
        return SystemAccessor.getProximityTarget();
    }

    public ThreadSwitchingTarget getThreadSwitcher() {
        return this.aslThreadSwitcher;
    }

    public TimerManager getTimerManager() {
        return this.timerManager;
    }

    public PropagatingPowerStateService getPowerStateService() {
        return this.powerStateService;
    }

    public DSIProxyAdapterFactory getDsiProxyAdapterFactory() {
        return this.dsiProxyAdapterFactory;
    }

    public BundleContext getBundleContext() {
        return ASLFrameworkFactory.getASLFrameworkAPI().getServices().getBundleContext();
    }

    public ASLStartupv7rAPI getAslStartupv7rAPI() {
        return this.aslStartupv7rAPI;
    }

    public GenericEvents getGenericEvents() {
        return this.genericEvents;
    }

    public PersonalizationService getPersonalizationService() {
        return this.personalizationService;
    }

    public AsyncServiceFactory getAsyncServiceFactory() {
        if (this.asyncServiceFactory == null) {
            this.asyncServiceFactory = this.retrieveAsyncFactory(this.getBundleContext(), this.asl1Logger);
        }
        return this.asyncServiceFactory;
    }

    public ASLCarVehicleAPI getAslCarVehicleApi() {
        return this.aslCarVehicleApi;
    }

    public ASLDiagnosisAPI getAslDiagnosisApi() {
        return this.aslDiagnosisApi;
    }

    public AbtFeatureServiceImpl getAbtFeatureServiceImpl() {
        if (this.abtFeatureServiceImpl == null) {
            AbtFeatures abtFeatures = this.systemCommonPersistenceService.loadAbtFeatures();
            this.abtFeatureServiceImpl = new AbtFeatureServiceImpl(abtFeatures);
        }
        return this.abtFeatureServiceImpl;
    }

    public SystemEarlyPersistenceService getEarlyPersistenceService() {
        return this.systemEarlyPersistenceService;
    }

    public KeyLockManager getKeyLockManager() {
        return this.keyLockManager;
    }

    public SystemStateService getSystemStateService() {
        return this.systemStateService;
    }

    public void setSystemStateService(SystemStateService systemStateService) {
        this.systemStateService = systemStateService;
    }

    public SystemCommonPersistenceService getSystemCommonPersistenceService() {
        return this.systemCommonPersistenceService;
    }

    public FactoryResetService getFactoryResetService() {
        if (this.factoryResetService == null) {
            this.factoryResetService = new FactoryResetServiceFactory((SystemServices)this).createFactoryResetService();
        }
        return this.factoryResetService;
    }

    public CioDispatcher getCioDispatcher() {
        if (this.cioDispatcher == null) {
            this.cioDispatcher = (CioDispatcher)this.getOsgiService(this.getBundleContext(), class$de$vw$mib$cio$CioDispatcher == null ? (class$de$vw$mib$cio$CioDispatcher = SystemServicesImpl.class$("de.vw.mib.cio.CioDispatcher")) : class$de$vw$mib$cio$CioDispatcher);
        }
        return this.cioDispatcher;
    }

    public CioDictionary getCioDictionary() {
        if (this.cioDictionary == null) {
            this.cioDictionary = (CioDictionary)this.getOsgiService(this.getBundleContext(), class$de$vw$mib$cio$CioDictionary == null ? (class$de$vw$mib$cio$CioDictionary = SystemServicesImpl.class$("de.vw.mib.cio.CioDictionary")) : class$de$vw$mib$cio$CioDictionary);
        }
        return this.cioDictionary;
    }

    public ValetParkingService getValetParkingService() {
        if (this.valetParkingService == null) {
            this.valetParkingService = this.createValetParkingService(this.systemCommonPersistenceService);
        }
        return this.valetParkingService;
    }

    public ValetParkingTestmodeService getValetParkingTestmodeService() {
        return this.valetParkingTestmodeService;
    }

    public ProximityServiceImpl getProximityService() {
        if (this.proximityService == null) {
            this.proximityService = new ProximityServiceFactory().createProximityService(this);
        }
        return this.proximityService;
    }

    public ClockManager getClockManager() {
        if (this.standByClockManager == null) {
            PersistedBooleanCallback persistedBooleanCallback = new PersistedBooleanCallback(this){
                private final SystemServicesImpl this$0;
                {
                    this.this$0 = systemServicesImpl;
                }

                public void set(SystemCommon systemCommon, boolean bl) {
                    if (SystemServicesImpl.access$000(this.this$0)) {
                        systemCommon.setShowClock(true);
                    } else {
                        systemCommon.setShowClock(bl);
                    }
                }

                public boolean getDefault() {
                    if (SystemServicesImpl.access$000(this.this$0)) {
                        return true;
                    }
                    return PersistenceDefaults.getDefaultShowClock();
                }

                public boolean get(SystemCommon systemCommon) {
                    if (SystemServicesImpl.access$000(this.this$0)) {
                        return true;
                    }
                    return systemCommon.isShowClock();
                }
            };
            this.standByClockManager = new ClockManager(this, 1420020, 1073743198, 1693, persistedBooleanCallback);
        }
        return this.standByClockManager;
    }

    public ClockManager getDisplayOffClockManager() {
        if (this.displayOffClockManager == null) {
            PersistedBooleanCallback persistedBooleanCallback = new PersistedBooleanCallback(this){
                private final SystemServicesImpl this$0;
                {
                    this.this$0 = systemServicesImpl;
                }

                public void set(SystemCommon systemCommon, boolean bl) {
                    systemCommon.setDisplayOffClock(bl);
                }

                public boolean getDefault() {
                    return PersistenceDefaults.getDefaultDisplayOffClock();
                }

                public boolean get(SystemCommon systemCommon) {
                    return systemCommon.isDisplayOffClock();
                }
            };
            this.displayOffClockManager = new ClockManager(this, 1420025, 1075841857, 2110055, persistedBooleanCallback);
        }
        return this.displayOffClockManager;
    }

    public SystemKeyUtil getSystemKeyUtil() {
        return SystemKeyUtil.getInstance();
    }

    public EventDispatcherHSM getEventDispatcher() {
        return this.eventDispatcher;
    }

    public CioFactory getCioFactory() {
        if (this.cioFactory == null) {
            this.cioFactory = (CioFactory)this.getOsgiService(this.getBundleContext(), class$de$vw$mib$cio$CioFactory == null ? (class$de$vw$mib$cio$CioFactory = SystemServicesImpl.class$("de.vw.mib.cio.CioFactory")) : class$de$vw$mib$cio$CioFactory);
        }
        return this.cioFactory;
    }

    public SystemHasBridge getSystemHasBridge() {
        return SystemHasBridgeImpl.getInstance();
    }

    public WizardService getWizardService() {
        if (this.wizardService == null) {
            this.wizardService = ASLGlobalSetupWizardFactory.getGlobalSetupWizardApi().getWizardService();
        }
        return this.wizardService;
    }

    public ASLOnlineCoreServices getOnlineCoreServices() {
        return this.onlineCoreServices;
    }

    public ASLParkingAPI getParkingAPI() {
        return this.parkingAPI;
    }

    public PropagatingDateTimeService getDateTimeService() {
        return this.dateTimeService;
    }

    public DayNightService getDayNightService() {
        if (this.dayNightService == null) {
            this.dayNightService = new DayNightServiceImpl(this.getDsiProxy(), this.getAsl1Logger());
        }
        return this.dayNightService;
    }

    public PropagatingSpaceGestureService getSpaceGestureService() {
        return this.gestureService;
    }

    public ClampSignalService getClampSignalService() {
        if (this.clampSignalService == null) {
            this.clampSignalService = new ClampSignalServiceImpl(this.getDsiProxy(), this.getThreadSwitcher());
        }
        return this.clampSignalService;
    }

    public UserInteractionLockService getUserInteractionLockService() {
        if (this.userInteractionLockService == null) {
            this.userInteractionLockService = new UserInteractionLockServiceImpl(this.getSystemEventDispatcher(), this.getValetParkingService());
        }
        return this.userInteractionLockService;
    }

    public ConfigurationManagerAsyncValueSetterService getConfigurationManagerAsyncValueSetterService() {
        if (this.asyncValueSetterService == null) {
            this.asyncValueSetterService = (ConfigurationManagerAsyncValueSetterService)this.getOsgiService(this.getBundleContext(), class$de$vw$mib$configuration$ConfigurationManagerAsyncValueSetterService == null ? (class$de$vw$mib$configuration$ConfigurationManagerAsyncValueSetterService = SystemServicesImpl.class$("de.vw.mib.configuration.ConfigurationManagerAsyncValueSetterService")) : class$de$vw$mib$configuration$ConfigurationManagerAsyncValueSetterService);
        }
        return this.asyncValueSetterService;
    }

    public ContentProcessorManager getContentProcessorManager() {
        if (this.contentProcessorManager == null) {
            this.contentProcessorManager = new ContentProcessorManagerFactory().create(this);
        }
        return this.contentProcessorManager;
    }

    public SystemData getSystemData() {
        return SystemData.getInstance();
    }

    private ValetParkingService createValetParkingService(SystemCommonPersistenceService systemCommonPersistenceService) {
        return new ValetParkingServiceFactory().createValetParkingService(this, systemCommonPersistenceService);
    }

    private AsyncServiceFactory retrieveAsyncFactory(BundleContext bundleContext, Logger logger) {
        return new SystemServicesOsgiUtil(bundleContext, logger).retrieveAsyncServiceFactory();
    }

    private Object getOsgiService(BundleContext bundleContext, Class clazz) {
        ServiceReference serviceReference = bundleContext.getServiceReference(clazz.getName());
        return bundleContext.getService(serviceReference);
    }

    public EmergencyAnnouncementService getEmergencyAnnouncementService() {
        if (this.eaService == null) {
            this.eaService = new EmergencyAnnouncementServiceImpl(this.asl1Logger, this.getThreadSwitcher());
        }
        return this.eaService;
    }

    private MenuManager getMenuManager() {
        if (this.menuManager == null) {
            this.menuManager = new MenuManager(this);
        }
        return this.menuManager;
    }

    public StageContentProcessor getStageContentProcessor() {
        if (this.stageContentProcessor == null) {
            this.stageContentProcessor = new StageContentProcessor(this);
        }
        return this.stageContentProcessor;
    }

    public StageContentRequestAdmin getStageContentRequestAdmin() {
        if (this.stageContentRequestAdmin == null) {
            this.stageContentRequestAdmin = new StageContentRequestAdminImpl(this.getAsl1Logger());
        }
        return this.stageContentRequestAdmin;
    }

    public StageContentRequestProcessor getStageContentRequestProcessor() {
        if (this.stageContentRequestProcessor == null) {
            this.stageContentRequestProcessor = new StageContentRequestProcessorImpl(this.getMenuManager(), this.getStageContentProcessor(), this.getStageContentRequestAdmin());
        }
        return this.stageContentRequestProcessor;
    }

    public ContentIdValidator getContentIdValidator() {
        if (this.contentIdValidator == null) {
            this.contentIdValidator = new ContentIdValidatorImpl(this.getAsl1Logger());
        }
        return this.contentIdValidator;
    }

    public Logger getAsl2Logger() {
        return this.asl2Logger;
    }

    private boolean isNAR() {
        return this.configManagerDiag.isFeatureFlagSet(106);
    }

    static Class class$(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new NoClassDefFoundError().initCause(classNotFoundException);
        }
    }

    static boolean access$000(SystemServicesImpl systemServicesImpl) {
        return systemServicesImpl.isNAR();
    }
}
