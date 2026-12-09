/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.ASLPropertyManager
 *  de.vw.mib.asl.api.media.services.sources.MediaEjectionService
 *  de.vw.mib.asl.api.media.services.sources.SourceId
 *  de.vw.mib.asl.api.media.services.sources.medialist.MediaIndicationListener
 *  de.vw.mib.asl.api.media.services.sources.medialist.MediaIndicationService
 *  de.vw.mib.asl.api.system.ASLSystemFactory
 *  de.vw.mib.asl.api.system.DriverDistractionPreventionThresholdListener
 *  de.vw.mib.asl.api.system.contentprocessor.AbstractContentProcessor
 *  de.vw.mib.asl.api.system.contentprocessor.ContentProcessorManager
 *  de.vw.mib.asl.api.system.factoryreset.AbstractFactoryResetParticipant
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetCallback
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetComponents
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetParticipant
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetService
 *  de.vw.mib.asl.api.system.systemstate.SystemStateService
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIServiceStateListener
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIServiceStateListenerAdapter
 *  de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory
 *  de.vw.mib.asl.framework.api.framework.component.ASLComponentAPICallback
 *  de.vw.mib.asl.framework.api.framework.component.ASLComponentRegistry
 *  de.vw.mib.asl.framework.api.persistence2.AbstractProfileChangeHandler
 *  de.vw.mib.asl.framework.api.persistence2.ProfileChangeListener
 *  de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rAPI
 *  de.vw.mib.asl.framework.internal.framework.AbstractASLTarget
 *  de.vw.mib.asl.framework.internal.framework.dsi.util.RuntimeGeneratedConstants
 *  de.vw.mib.asl.internal.impl.system.SystemServicesInstaller
 *  de.vw.mib.asl.internal.impl.system.SystemServicesProvider
 *  de.vw.mib.asl.internal.impl.system.ddp.DdpGetterNhtsaSpeedLimitExceeded
 *  de.vw.mib.asl.internal.impl.system.powerstate.DSIPowerManagementListenerAdapter
 *  de.vw.mib.asl.internal.impl.system.systemstate.SystemStateServiceImpl
 *  de.vw.mib.configuration.ConfigurationManager
 *  de.vw.mib.configuration.ConfigurationManagerDiag
 *  de.vw.mib.configuration.NvListener
 *  de.vw.mib.event.dispatcher.SystemEventDispatcher
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.Target
 *  de.vw.mib.log4mib.Logger
 *  org.dsi.ifc.base.DSIListener
 *  org.dsi.ifc.generalvehiclestates.DSIGeneralVehicleStates
 *  org.dsi.ifc.generalvehiclestates.DSIGeneralVehicleStatesListener
 *  org.dsi.ifc.global.CarBCTemperature
 *  org.dsi.ifc.global.CarViewOption
 *  org.dsi.ifc.powermanagement.ClampSignal
 *  org.dsi.ifc.powermanagement.DSIPowerManagement
 *  org.dsi.ifc.powermanagement.DSIPowerManagementListener
 */
package de.vw.mib.asl.internal.system;

import de.vw.mib.asl.ASLPropertyManager;
import de.vw.mib.asl.api.car.pso.PersonalizationService;
import de.vw.mib.asl.api.media.services.sources.MediaEjectionService;
import de.vw.mib.asl.api.media.services.sources.SourceId;
import de.vw.mib.asl.api.media.services.sources.medialist.MediaIndicationListener;
import de.vw.mib.asl.api.media.services.sources.medialist.MediaIndicationService;
import de.vw.mib.asl.api.system.ASLSystemFactory;
import de.vw.mib.asl.api.system.DriverDistractionPreventionThresholdListener;
import de.vw.mib.asl.api.system.contentprocessor.AbstractContentProcessor;
import de.vw.mib.asl.api.system.contentprocessor.ContentProcessorManager;
import de.vw.mib.asl.api.system.factoryreset.AbstractFactoryResetParticipant;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetCallback;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetComponents;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetParticipant;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetService;
import de.vw.mib.asl.api.system.systemstate.SystemStateService;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.dsiproxy.DSIServiceStateListener;
import de.vw.mib.asl.framework.api.dsiproxy.DSIServiceStateListenerAdapter;
import de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory;
import de.vw.mib.asl.framework.api.framework.component.ASLComponentAPICallback;
import de.vw.mib.asl.framework.api.framework.component.ASLComponentRegistry;
import de.vw.mib.asl.framework.api.persistence2.AbstractProfileChangeHandler;
import de.vw.mib.asl.framework.api.persistence2.ProfileChangeListener;
import de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rAPI;
import de.vw.mib.asl.framework.internal.framework.AbstractASLTarget;
import de.vw.mib.asl.framework.internal.framework.dsi.util.RuntimeGeneratedConstants;
import de.vw.mib.asl.internal.impl.system.SystemServicesInstaller;
import de.vw.mib.asl.internal.impl.system.SystemServicesProvider;
import de.vw.mib.asl.internal.impl.system.ddp.DdpGetterNhtsaSpeedLimitExceeded;
import de.vw.mib.asl.internal.impl.system.powerstate.DSIPowerManagementListenerAdapter;
import de.vw.mib.asl.internal.impl.system.systemstate.SystemStateServiceImpl;
import de.vw.mib.asl.internal.system.AslCopyrightFetcher;
import de.vw.mib.asl.internal.system.DsiCarKombiListenerAdapter;
import de.vw.mib.asl.internal.system.DsiGeneralVehicleStatesListenerAdapter;
import de.vw.mib.asl.internal.system.MediaDeviceUpdater;
import de.vw.mib.asl.internal.system.OffclockLayoutNvListener;
import de.vw.mib.asl.internal.system.PersonalizationResetAvailablityUpdater;
import de.vw.mib.asl.internal.system.SystemAccessor;
import de.vw.mib.asl.internal.system.SystemData;
import de.vw.mib.asl.internal.system.SystemServices;
import de.vw.mib.asl.internal.system.abtfeatures.AbtFeatureUpdater;
import de.vw.mib.asl.internal.system.ambient.ColorSRGBUpdater;
import de.vw.mib.asl.internal.system.has.AslTargetSystemHas;
import de.vw.mib.asl.internal.system.has.SystemHasBridgeImpl;
import de.vw.mib.asl.internal.system.input.InputDeviceRegistrator;
import de.vw.mib.asl.internal.system.input.gesture.SpaceGestureManager;
import de.vw.mib.asl.internal.system.keypanel.SensorKeyToneManager;
import de.vw.mib.asl.internal.system.processor.stage.CarPreventClimateOnKoreaEwsPermission;
import de.vw.mib.asl.internal.system.processor.stage.SmiPreventDisplayOnKoreaEwsPermission;
import de.vw.mib.asl.internal.system.processor.stage.StageContentProcessor;
import de.vw.mib.asl.internal.system.processor.stage.StageContentRequestAdmin;
import de.vw.mib.asl.internal.system.setup.SetupTarget;
import de.vw.mib.asl.internal.system.util.SystemLogger;
import de.vw.mib.asl.internal.system.util.SystemUtil;
import de.vw.mib.asl.internal.system.util.VersionNumberUpdater;
import de.vw.mib.asl.systemcommon.persistence.SystemCommon;
import de.vw.mib.asl.systemcommon.persistence.SystemCommonPersistenceService;
import de.vw.mib.asl.systemcommon.persistence.SystemCommonPersistenceServiceImpl;
import de.vw.mib.configuration.ConfigurationManager;
import de.vw.mib.configuration.ConfigurationManagerDiag;
import de.vw.mib.configuration.NvListener;
import de.vw.mib.event.dispatcher.SystemEventDispatcher;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.Target;
import de.vw.mib.log4mib.Logger;
import org.dsi.ifc.base.DSIListener;
import org.dsi.ifc.carkombi.BCViewOptions;
import org.dsi.ifc.carkombi.DSICarKombi;
import org.dsi.ifc.carkombi.DSICarKombiListener;
import org.dsi.ifc.generalvehiclestates.DSIGeneralVehicleStates;
import org.dsi.ifc.generalvehiclestates.DSIGeneralVehicleStatesListener;
import org.dsi.ifc.global.CarBCTemperature;
import org.dsi.ifc.global.CarViewOption;
import org.dsi.ifc.powermanagement.ClampSignal;
import org.dsi.ifc.powermanagement.DSIPowerManagement;
import org.dsi.ifc.powermanagement.DSIPowerManagementListener;

public final class AslTargetSystemGeneral
extends AbstractASLTarget
implements DSIServiceStateListener {
    private static final int OUTSIDE_TEMPERATURE_MULTIPLIER = 10;
    String copyrightPath = null;
    String copyrightIndexPath = null;
    MediaEjectionService mediaEjectionService;
    private SystemData systemData = SystemData.getInstance();
    private boolean valueClamp15 = false;
    private boolean nightDesign = false;
    private boolean dayNightMode = false;
    private boolean dayNightInitallyTriggered = false;
    private CarBCTemperature outsideTemperature;
    private boolean outsideTemperatureValid = false;
    private CarViewOption outsideTemperatureViewOption = null;
    private boolean naviTargetReady = false;
    private final SystemServices systemServices = SystemServicesProvider.getSystemServices();
    private final DSIProxy dsiProxy = this.systemServices.getDsiProxy();
    private final ASLStartupv7rAPI aslStartupv7rAPI = this.systemServices.getAslStartupv7rAPI();
    private final SystemCommonPersistenceServiceImpl systemCommonPersistenceService = SystemCommonPersistenceServiceImpl.getInstance();
    private final ConfigurationManagerDiag configManagerDiag = this.systemServices.getConfigManagerDiag();
    private final PersonalizationService personalizationService = this.systemServices.getPersonalizationService();
    private final ASLPropertyManager propertyManager = this.systemServices.getPropertyManager();
    private final SystemEventDispatcher systemEventDispatcher = this.systemServices.getSystemEventDispatcher();
    private AslCopyrightFetcher fetcher = null;
    private SystemCommon systemCommonPersistence;
    private DSIGeneralVehicleStates dsiGeneralVehicleStates;
    private DSIListener dsiGeneralVehicleStatesListener;
    private SystemLogger systemLogger;
    static Class class$org$dsi$ifc$carkombi$DSICarKombi;
    static Class class$org$dsi$ifc$generalvehiclestates$DSIGeneralVehicleStates;
    static Class class$de$vw$mib$asl$api$media$services$sources$MediaEjectionService;
    static Class class$de$vw$mib$asl$api$media$services$sources$medialist$MediaIndicationService;
    static Class class$org$dsi$ifc$powermanagement$DSIPowerManagement;

    public AslTargetSystemGeneral(GenericEvents genericEvents, int n, String string) throws Exception {
        super(genericEvents, n, string);
        this.initializeTarget();
    }

    public AslTargetSystemGeneral(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
        this.initializeTarget();
    }

    private void initializeTarget() {
        SystemAccessor.setGeneralTarget(this);
        this.dsiProxy.addServiceStateListener(class$org$dsi$ifc$carkombi$DSICarKombi == null ? (class$org$dsi$ifc$carkombi$DSICarKombi = AslTargetSystemGeneral.class$("org.dsi.ifc.carkombi.DSICarKombi")) : class$org$dsi$ifc$carkombi$DSICarKombi, (DSIServiceStateListener)this);
        this.systemLogger = new SystemLogger(this.systemServices.getAsl1Logger(), ((Object)((Object)this)).getClass());
    }

    public int getSubClassifier() {
        return 2048;
    }

    public void gotEvent(EventGeneric eventGeneric) throws Exception {
        switch (eventGeneric.getReceiverEventId()) {
            case 5: {
                this.processPing(eventGeneric);
                break;
            }
            case 106: {
                this.processPowerOn();
                break;
            }
            case 4300062: {
                this.systemLogger.trace("Event ASLSystemServiceIds.RELOAD_PERSISTABLES received.");
                this.initDataFromPersistence();
                break;
            }
            case 4300057: {
                String string = eventGeneric.getString(0);
                if (string == null) {
                    string = "NO DB DATA";
                    this.systemLogger.warn("Event ASLSystemServiceIds.NAV_DB_VERSION received. Nav DB version is null.");
                } else {
                    this.systemLogger.trace(new Object[]{"Event ASLSystemServiceIds.NAV_DB_VERSION received. Nav DB version: ", string});
                }
                AslTargetSystemGeneral.writeStringToDatapool((int)1613, (String)string);
                break;
            }
            case 1073744318: {
                this.processAslDownLoadCopyrightInfo();
                break;
            }
            case 1073744319: {
                this.processAslDownUnloadCopyrightInfo();
                break;
            }
            case 1073743175: {
                int n = eventGeneric.getInt(0);
                AslTargetSystemGeneral.writeIntegerToDatapool((int)1612, (int)n);
                break;
            }
            case 1073743200: {
                this.processAslDownToggleSpellerLayout();
                break;
            }
            case 1073743207: {
                this.processAslDownUnmountUsbStorage(0);
                break;
            }
            case 1073744571: {
                this.processAslDownUnmountUsbStorage(1);
                break;
            }
            case 1075841842: {
                this.processAslDownUnmountUsbStorage(2);
                break;
            }
            case 1075841843: {
                this.processAslDownUnmountUsbStorage(3);
                break;
            }
        }
    }

    public void registered(String string, int n) {
        String string2 = string.intern();
        if (string2 == RuntimeGeneratedConstants.SERVICE_TS_NS[23]) {
            this.setNotificationForCarKombi();
            this.dsiProxy.removeServiceStateListener(class$org$dsi$ifc$carkombi$DSICarKombi == null ? (class$org$dsi$ifc$carkombi$DSICarKombi = AslTargetSystemGeneral.class$("org.dsi.ifc.carkombi.DSICarKombi")) : class$org$dsi$ifc$carkombi$DSICarKombi, (DSIServiceStateListener)this);
        }
    }

    public void unregistered(String string, int n) {
    }

    void dsiGeneralVehicleStatesUpdateDisplayDayNightDesign(boolean bl) {
        this.systemLogger.trace(new Object[]{"dsiGeneralVehicleStatesUpdateDisplayDayNightDesign called. displayNightDesign = ", new Boolean(bl)});
        this.nightDesign = bl;
        this.processDayNight(this.configManagerDiag.getSystemDayNightModeDefault());
    }

    void dsiCarKombiUpdateBCViewOptions(BCViewOptions bCViewOptions) {
        this.outsideTemperatureViewOption = bCViewOptions.outsideTemperature;
        this.updateOutsideTemperatureAvailability();
    }

    void dsiCarKombiUpdateBCOutsideTemperature(CarBCTemperature carBCTemperature) {
        this.outsideTemperature = carBCTemperature;
        this.systemLogger.trace(new Object[]{"dsiCarKombiUpdateBCOutsideTemperature called. ", carBCTemperature});
        this.updateOutsideTemperature();
    }

    void dsiPowerManagementUpdateClampSignal(ClampSignal clampSignal) {
        this.valueClamp15 = clampSignal.clamp15;
        this.updateOutsideTemperatureAvailability();
    }

    public int getDefaultTargetId() {
        return 5602;
    }

    boolean isNaviTargetReady() {
        return this.naviTargetReady;
    }

    void updateOutsideTemperature() {
        this.updateOutsideTemperatureAvailability();
        if (this.outsideTemperature != null) {
            float f = this.outsideTemperature.temperatureValue;
            if (this.outsideTemperature.temperatureUnit == 0) {
                if (this.systemData.getTemperatureUnit() == 1) {
                    f = SystemUtil.getTemperatureCelsius2Fahrenheit(f);
                }
            } else if (this.outsideTemperature.temperatureUnit == 1 && this.systemData.getTemperatureUnit() == 0) {
                f = SystemUtil.getTemperatureFahrenheit2Celsius(f);
            }
            int n = (int)(f * 10.0f);
            this.systemLogger.trace(new Object[]{"updateOutsideTemperature: Write temperature to datapool: ", new Integer(n)});
            AslTargetSystemGeneral.writeIntegerToDatapool((int)1614, (int)n);
        }
    }

    void loadDataFromSystemCommonPersistence() {
        this.systemCommonPersistence = this.systemCommonPersistenceService.loadSystemCommon();
        AslTargetSystemGeneral.writeIntegerToDatapool((int)1629, (int)this.systemCommonPersistence.getSpellerLayout());
        AslTargetSystemGeneral.writeBooleanToDatapool((int)2110057, (boolean)this.systemCommonPersistence.isClimateECUhasMenuHK());
    }

    void processRevertSystemGeneral() {
        this.systemLogger.trace("processRevertSystemGeneral called.");
        int n = this.configManagerDiag.getSystemSpellerLayoutDefault();
        if (this.systemCommonPersistence.getSpellerLayout() != n) {
            this.systemCommonPersistence.setSpellerLayout(n);
            AslTargetSystemGeneral.writeIntegerToDatapool((int)1629, (int)n);
        }
        int n2 = this.configManagerDiag.getSystemDayNightModeDefault();
        this.processDayNight(n2);
        AslTargetSystemGeneral.writeIntegerToDatapool((int)1602, (int)n2);
    }

    private void processAslDownToggleSpellerLayout() {
        int n = this.systemCommonPersistence.getSpellerLayout() == 0 ? 1 : 0;
        this.systemCommonPersistence.setSpellerLayout(n);
        AslTargetSystemGeneral.writeIntegerToDatapool((int)1629, (int)n);
    }

    private void initDataFromPersistence() {
        int n = this.configManagerDiag.getSystemDayNightModeDefault();
        AslTargetSystemGeneral.writeIntegerToDatapool((int)1602, (int)n);
        this.processDayNight(n);
        this.loadDataFromSystemCommonPersistence();
        this.systemCommonPersistenceService.addProfileChangeListener((ProfileChangeListener)this.createProfileChangeListener());
    }

    private AbstractProfileChangeHandler createProfileChangeListener() {
        return new AbstractProfileChangeHandler(this){
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
            }

            protected void prepareForProfileChange() {
                this.notifyReadyForProfileSwitch();
            }

            protected void changeProfile() {
                this.this$0.loadDataFromSystemCommonPersistence();
                this.notifyProfileChanged(true);
            }
        };
    }

    private void processPowerOn() {
        this.systemLogger.trace("processPowerOn called.");
        this.registerPersonalizationResetAvailabilityUpdater();
        this.registerMediaDeviceUpdater();
        if (!this.aslStartupv7rAPI.isNonCustomerSwdlIsInProgress()) {
            this.systemLogger.trace("processPowerOn: no SWDL in progress (enter).");
            this.setNotificationForPowerManagement();
            this.setNotificationForGeneralVehicleStates();
            this.dsiProxy.addServiceStateListener(class$org$dsi$ifc$generalvehiclestates$DSIGeneralVehicleStates == null ? (class$org$dsi$ifc$generalvehiclestates$DSIGeneralVehicleStates = AslTargetSystemGeneral.class$("org.dsi.ifc.generalvehiclestates.DSIGeneralVehicleStates")) : class$org$dsi$ifc$generalvehiclestates$DSIGeneralVehicleStates, (DSIServiceStateListener)this.createDsiServiceStateAdapter());
            this.initDataFromPersistence();
            this.instantiateHasTarget();
            new AbtFeatureUpdater(this.systemServices);
            this.createSystemStateService();
            this.createProximityServie();
            new SetupTarget(this.systemServices);
            new SensorKeyToneManager(this.systemServices);
            new VersionNumberUpdater(this.systemServices).run();
            this.createDayNightService();
            new ColorSRGBUpdater(this.systemServices.getBundleContext(), this.systemServices.getSystemHasBridge()).registerAmbientHmiAndSrgbColor();
            new SpaceGestureManager(this.systemServices).run();
            this.registerFactoryResetParticipant();
            this.initOffclockLayout();
            ASLSystemFactory.getSystemApi().getDriverDistractionPreventionService().addDriverDistractionPreventionListener((DriverDistractionPreventionThresholdListener)new DdpGetterNhtsaSpeedLimitExceeded(this.systemServices.getPropertyManager()));
            this.systemLogger.trace("processPowerOn: no SWDL in progress (exit).");
        }
        ContentProcessorManager contentProcessorManager = this.systemServices.getContentProcessorManager();
        StageContentProcessor stageContentProcessor = this.systemServices.getStageContentProcessor();
        contentProcessorManager.registerContentProcessor((AbstractContentProcessor)stageContentProcessor);
        this.createAndAddStageContentPermissions();
        new InputDeviceRegistrator(this.systemServices).registerInputDevices();
    }

    private void createAndAddStageContentPermissions() {
        StageContentRequestAdmin stageContentRequestAdmin = this.systemServices.getStageContentRequestAdmin();
        stageContentRequestAdmin.addPermission(new CarPreventClimateOnKoreaEwsPermission(this.systemServices.getEmergencyAnnouncementService()));
        stageContentRequestAdmin.addPermission(new SmiPreventDisplayOnKoreaEwsPermission(this.systemServices.getEmergencyAnnouncementService()));
    }

    private void createDayNightService() {
        this.systemServices.getDayNightService();
    }

    private void createProximityServie() {
        this.systemServices.getProximityService();
    }

    private void initOffclockLayout() {
        int n = this.systemCommonPersistence.getOffclockLayout();
        this.configManagerDiag.setOffClockLayout(n);
        OffclockLayoutNvListener offclockLayoutNvListener = new OffclockLayoutNvListener(this.systemCommonPersistence, (ConfigurationManager)this.configManagerDiag);
        this.configManagerDiag.addNvListener((NvListener)offclockLayoutNvListener, 5);
    }

    private void registerFactoryResetParticipant() {
        FactoryResetService factoryResetService = SystemServicesProvider.getSystemServices().getFactoryResetService();
        AbstractFactoryResetParticipant abstractFactoryResetParticipant = new AbstractFactoryResetParticipant(this){
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
            }

            public void reset(FactoryResetCallback factoryResetCallback, int n) {
                this.this$0.processRevertSystemGeneral();
                factoryResetCallback.notifyResetDone();
            }
        };
        factoryResetService.addParticipant((FactoryResetParticipant)abstractFactoryResetParticipant, FactoryResetComponents.SYSTEM);
    }

    private void registerMediaDeviceUpdater() {
        ASLComponentRegistry aSLComponentRegistry = ASLFrameworkFactory.getASLFrameworkAPI().getServices().getASLComponentRegistry();
        this.acquireMediaIndicationService(aSLComponentRegistry);
        this.acquireMediaEjectionService(aSLComponentRegistry);
    }

    private void acquireMediaEjectionService(ASLComponentRegistry aSLComponentRegistry) {
        aSLComponentRegistry.requestAPI(class$de$vw$mib$asl$api$media$services$sources$MediaEjectionService == null ? (class$de$vw$mib$asl$api$media$services$sources$MediaEjectionService = AslTargetSystemGeneral.class$("de.vw.mib.asl.api.media.services.sources.MediaEjectionService")) : class$de$vw$mib$asl$api$media$services$sources$MediaEjectionService, new ASLComponentAPICallback(this){
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
            }

            public void registered(Class clazz, Object object) {
                this.this$0.mediaEjectionService = (MediaEjectionService)object;
            }
        });
    }

    private void acquireMediaIndicationService(ASLComponentRegistry aSLComponentRegistry) {
        Logger logger = SystemServicesProvider.getSystemServices().getAsl1Logger();
        MediaDeviceUpdater mediaDeviceUpdater = new MediaDeviceUpdater(this.propertyManager, this.systemEventDispatcher, logger);
        aSLComponentRegistry.requestAPI(class$de$vw$mib$asl$api$media$services$sources$medialist$MediaIndicationService == null ? (class$de$vw$mib$asl$api$media$services$sources$medialist$MediaIndicationService = AslTargetSystemGeneral.class$("de.vw.mib.asl.api.media.services.sources.medialist.MediaIndicationService")) : class$de$vw$mib$asl$api$media$services$sources$medialist$MediaIndicationService, new ASLComponentAPICallback(this, mediaDeviceUpdater){
            private final MediaDeviceUpdater val$deviceUpdater;
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
                this.val$deviceUpdater = mediaDeviceUpdater;
            }

            public void registered(Class clazz, Object object) {
                MediaIndicationService mediaIndicationService = (MediaIndicationService)object;
                mediaIndicationService.registerSystemIndicationListener((MediaIndicationListener)this.val$deviceUpdater);
            }
        });
    }

    private void createSystemStateService() {
        SystemStateServiceImpl systemStateServiceImpl = new SystemStateServiceImpl((SystemCommonPersistenceService)SystemCommonPersistenceServiceImpl.getInstance());
        new SystemServicesInstaller().installSystemStateService((SystemStateService)systemStateServiceImpl);
    }

    private void registerPersonalizationResetAvailabilityUpdater() {
        PersonalizationResetAvailablityUpdater personalizationResetAvailablityUpdater = new PersonalizationResetAvailablityUpdater(this.propertyManager);
        this.personalizationService.addListener(personalizationResetAvailablityUpdater);
        boolean bl = this.personalizationService.getResetState() == 3;
        personalizationResetAvailablityUpdater.updateDatapoolValue(bl);
    }

    private void instantiateHasTarget() {
        try {
            new AslTargetSystemHas(this.getMainObject(), SystemHasBridgeImpl.getInstance());
        }
        catch (Exception exception) {
            this.systemLogger.error("AslTargetSystemHas could not be instantiated.");
        }
    }

    private void processDayNight(int n) {
        this.systemLogger.trace("processDayNight called.");
        int n2 = n;
        if (n == 2) {
            n2 = this.nightDesign ? 1 : 0;
        }
        AslTargetSystemGeneral.writeIntegerToDatapool((int)1583, (int)n2);
        this.triggerDayNightService(0 == n2);
        SystemHasBridgeImpl.getInstance().setPropertyDayNightState(n2);
    }

    void setNotificationForGeneralVehicleStates() {
        this.systemLogger.trace("setNotificationForGeneralVehicleStates called.");
        try {
            if (this.dsiGeneralVehicleStatesListener == null) {
                this.dsiGeneralVehicleStates = (DSIGeneralVehicleStates)this.dsiProxy.getService((Target)this, class$org$dsi$ifc$generalvehiclestates$DSIGeneralVehicleStates == null ? (class$org$dsi$ifc$generalvehiclestates$DSIGeneralVehicleStates = AslTargetSystemGeneral.class$("org.dsi.ifc.generalvehiclestates.DSIGeneralVehicleStates")) : class$org$dsi$ifc$generalvehiclestates$DSIGeneralVehicleStates);
                this.dsiGeneralVehicleStatesListener = this.createDsiGeneralVehicleStatesListener();
            }
            this.dsiGeneralVehicleStates.setNotification(16, this.dsiGeneralVehicleStatesListener);
        }
        catch (Exception exception) {
            this.systemLogger.warn("Could not connect to DSIGeneralVehicleStates.");
        }
    }

    private DSIGeneralVehicleStatesListener createDsiGeneralVehicleStatesListener() {
        return new DsiGeneralVehicleStatesListenerAdapter(this){
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
            }

            public void updateDisplayDayNightDesign(boolean bl, int n) {
                if (n == 1) {
                    this.this$0.dsiGeneralVehicleStatesUpdateDisplayDayNightDesign(bl);
                }
            }
        };
    }

    private void setNotificationForPowerManagement() {
        this.systemLogger.trace("setNotificationForPowerManagement called.");
        DSIPowerManagementListener dSIPowerManagementListener = this.createDsiPowerManagementListener();
        DSIPowerManagement dSIPowerManagement = (DSIPowerManagement)this.dsiProxy.getService((Target)this, class$org$dsi$ifc$powermanagement$DSIPowerManagement == null ? (class$org$dsi$ifc$powermanagement$DSIPowerManagement = AslTargetSystemGeneral.class$("org.dsi.ifc.powermanagement.DSIPowerManagement")) : class$org$dsi$ifc$powermanagement$DSIPowerManagement);
        dSIPowerManagement.setNotification(4, (DSIListener)dSIPowerManagementListener);
    }

    private DSIPowerManagementListener createDsiPowerManagementListener() {
        return new DSIPowerManagementListenerAdapter(this){
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
            }

            public void updateClampSignal(ClampSignal clampSignal, int n) {
                if (n == 1) {
                    this.this$0.dsiPowerManagementUpdateClampSignal(clampSignal);
                }
            }
        };
    }

    private void setNotificationForCarKombi() {
        this.systemLogger.trace("setNotificationForCarKombi called.");
        DSICarKombiListener dSICarKombiListener = this.createDsiCarKombiListener();
        DSICarKombi dSICarKombi = (DSICarKombi)this.dsiProxy.getService((Target)this, class$org$dsi$ifc$carkombi$DSICarKombi == null ? (class$org$dsi$ifc$carkombi$DSICarKombi = AslTargetSystemGeneral.class$("org.dsi.ifc.carkombi.DSICarKombi")) : class$org$dsi$ifc$carkombi$DSICarKombi);
        dSICarKombi.setNotification(new int[]{65, 4}, dSICarKombiListener);
    }

    private DSICarKombiListener createDsiCarKombiListener() {
        return new DsiCarKombiListenerAdapter(this){
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
            }

            public void updateBCOutsideTemperature(CarBCTemperature carBCTemperature, int n) {
                if (n == 1) {
                    this.this$0.dsiCarKombiUpdateBCOutsideTemperature(carBCTemperature);
                }
            }

            public void updateBCViewOptions(BCViewOptions bCViewOptions, int n) {
                if (n == 1) {
                    this.this$0.dsiCarKombiUpdateBCViewOptions(bCViewOptions);
                }
            }
        };
    }

    private void triggerDayNightService(boolean bl) {
        boolean bl2 = false;
        if (!this.dayNightInitallyTriggered) {
            bl2 = true;
            this.dayNightInitallyTriggered = true;
        }
        if (bl != this.dayNightMode) {
            bl2 = true;
            this.dayNightMode = bl;
        }
        if (bl2) {
            EventGeneric eventGeneric = this.systemServices.getEventFactory().newEvent();
            eventGeneric.setBoolean(0, !bl);
            this.triggerObserver(4300038, eventGeneric);
        }
    }

    private void updateOutsideTemperatureAvailability() {
        boolean bl = false;
        if (this.outsideTemperatureViewOption != null && this.outsideTemperatureViewOption.state == 2 && this.valueClamp15 && this.outsideTemperature != null && this.outsideTemperature.state == 1) {
            bl = true;
        }
        if (bl != this.outsideTemperatureValid) {
            this.outsideTemperatureValid = bl;
            AslTargetSystemGeneral.writeBooleanToDatapool((int)1677, (boolean)bl);
        }
    }

    private void readCopyrightPaths() {
        this.copyrightPath = this.configManagerDiag.getCopyrightFilePath();
        this.copyrightIndexPath = this.configManagerDiag.getCopyrightIndexFilePath();
    }

    private void processAslDownLoadCopyrightInfo() {
        this.systemLogger.trace("processAslDownLoadCopyrightInfo called.");
        this.readCopyrightPaths();
        if (this.copyrightPath != null && this.copyrightIndexPath != null) {
            this.fetcher = new AslCopyrightFetcher(this);
        } else {
            this.systemLogger.error("Copyright paths could not be retrieved!");
        }
        this.systemLogger.trace("processAslDownLoadCopyrightInfo done.");
    }

    private void processAslDownUnloadCopyrightInfo() {
        this.systemLogger.trace("processAslDownUnloadCopyrightInfo called.");
        if (this.fetcher != null) {
            this.fetcher.close();
            this.fetcher = null;
        }
        this.copyrightPath = null;
        this.copyrightIndexPath = null;
    }

    private void processAslDownUnmountUsbStorage(int n) {
        this.mediaEjectionService.eject(new SourceId(2, n), null);
    }

    private void processPing(EventGeneric eventGeneric) {
        int n = eventGeneric.getSenderTargetId();
        switch (n) {
            case 1330009: {
                this.systemLogger.trace("Received PING from Navigation target, send value of nightDesign.");
                this.naviTargetReady = true;
                SystemAccessor.getUnitsTarget().triggerDistanceUnitChanged();
                if (!this.configManagerDiag.isFeatureFlagSet(401)) break;
                this.triggerObserver(4300059, null);
                break;
            }
            case 0x111700: {
                this.systemLogger.trace("Received PING from ASL_DISPLAYMANAGEMENT_INTERNAL_TARGET, send rvc and ami flags and inform power management.");
                SystemAccessor.getPowerManagementTarget().pingByDisplayManagement();
                SystemAccessor.getFeaturesAndCodingTarget().pingByDisplayManagement();
                break;
            }
            case 7800: {
                this.systemLogger.trace("Received PING from ASL_CONNECTIVITY_WLAN, send WLAN coding status.");
                SystemAccessor.getFeaturesAndCodingTarget().pingByWlan();
                break;
            }
            default: {
                this.systemLogger.trace(new Object[]{"processPing unimplemented senderTargetId ", new Integer(n), "."});
            }
        }
    }

    private DSIServiceStateListenerAdapter createDsiServiceStateAdapter() {
        return new DSIServiceStateListenerAdapter(this){
            private final AslTargetSystemGeneral this$0;
            {
                this.this$0 = aslTargetSystemGeneral;
            }

            public void registered(String string, int n) {
                this.this$0.setNotificationForGeneralVehicleStates();
            }
        };
    }

    static Class class$(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new NoClassDefFoundError().initCause(classNotFoundException);
        }
    }
}
