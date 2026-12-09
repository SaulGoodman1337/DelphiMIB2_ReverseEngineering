/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.api.system.ASLSystemAPI
 *  de.vw.mib.asl.api.system.AbtFeatureService
 *  de.vw.mib.asl.api.system.DriverDistractionPreventionService
 *  de.vw.mib.asl.api.system.FactorySettingsService
 *  de.vw.mib.asl.api.system.KeyListener
 *  de.vw.mib.asl.api.system.SharedSystemCommonPersistence
 *  de.vw.mib.asl.api.system.UnitChangeListener
 *  de.vw.mib.asl.api.system.VelocityThresholdService
 *  de.vw.mib.asl.api.system.content.ContentIdValidator
 *  de.vw.mib.asl.api.system.content.StageContentRequestProcessor
 *  de.vw.mib.asl.api.system.daynight.DayNightService
 *  de.vw.mib.asl.api.system.emergency.EmergencyAnnouncementService
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetService
 *  de.vw.mib.asl.api.system.input.SpaceGestureService
 *  de.vw.mib.asl.api.system.input.UserInteractionLockService
 *  de.vw.mib.asl.api.system.powerstate.ClampSignalService
 *  de.vw.mib.asl.api.system.powerstate.PowerStateService
 *  de.vw.mib.asl.api.system.proximity.ProximityService
 *  de.vw.mib.asl.api.system.systemstate.SystemStateService
 *  de.vw.mib.asl.api.system.valetparking.ValetParkingService
 *  de.vw.mib.asl.framework.api.diagnosis.ASLDiagnosisAPI
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.internal.framework.id.PreRegisteredIds
 *  de.vw.mib.asl.internal.impl.system.FactorySettingsServiceImpl
 *  de.vw.mib.asl.internal.impl.system.SharedSystemCommonPersistenceImpl
 *  de.vw.mib.asl.internal.impl.system.SystemServicesProvider
 *  de.vw.mib.asl.internal.impl.system.VelocityThresholdServiceImpl
 *  de.vw.mib.asl.internal.impl.system.clock.PropagatingDateTimeService
 *  de.vw.mib.asl.internal.impl.system.ddp.DdpInfoCollector
 *  de.vw.mib.asl.internal.impl.system.ddp.DriverDistractionPreventionServiceImpl
 *  de.vw.mib.asl.internal.impl.system.powerstate.PropagatingPowerStateService
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.ServiceRegister
 *  de.vw.mib.genericevents.ThreadSwitchingTarget
 *  de.vw.mib.log4mib.Logger
 *  de.vw.mib.threads.AsyncServiceFactory
 */
package de.vw.mib.asl.internal.system.api.impl;

import de.vw.mib.asl.api.car.vehicle.ASLCarVehicleAPI;
import de.vw.mib.asl.api.system.ASLSystemAPI;
import de.vw.mib.asl.api.system.AbtFeatureService;
import de.vw.mib.asl.api.system.DriverDistractionPreventionService;
import de.vw.mib.asl.api.system.FactorySettingsService;
import de.vw.mib.asl.api.system.KeyListener;
import de.vw.mib.asl.api.system.SharedSystemCommonPersistence;
import de.vw.mib.asl.api.system.UnitChangeListener;
import de.vw.mib.asl.api.system.VelocityThresholdService;
import de.vw.mib.asl.api.system.clock.DateTimeService;
import de.vw.mib.asl.api.system.content.ContentIdValidator;
import de.vw.mib.asl.api.system.content.StageContentRequestProcessor;
import de.vw.mib.asl.api.system.daynight.DayNightService;
import de.vw.mib.asl.api.system.emergency.EmergencyAnnouncementService;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetService;
import de.vw.mib.asl.api.system.input.SpaceGestureService;
import de.vw.mib.asl.api.system.input.UserInteractionLockService;
import de.vw.mib.asl.api.system.powerstate.ClampSignalService;
import de.vw.mib.asl.api.system.powerstate.PowerStateService;
import de.vw.mib.asl.api.system.proximity.ProximityService;
import de.vw.mib.asl.api.system.systemstate.SystemStateService;
import de.vw.mib.asl.api.system.valetparking.ValetParkingService;
import de.vw.mib.asl.framework.api.diagnosis.ASLDiagnosisAPI;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.internal.framework.id.PreRegisteredIds;
import de.vw.mib.asl.internal.impl.system.FactorySettingsServiceImpl;
import de.vw.mib.asl.internal.impl.system.SharedSystemCommonPersistenceImpl;
import de.vw.mib.asl.internal.impl.system.SystemServicesProvider;
import de.vw.mib.asl.internal.impl.system.VelocityThresholdServiceImpl;
import de.vw.mib.asl.internal.impl.system.clock.PropagatingDateTimeService;
import de.vw.mib.asl.internal.impl.system.ddp.DdpInfoCollector;
import de.vw.mib.asl.internal.impl.system.ddp.DriverDistractionPreventionServiceImpl;
import de.vw.mib.asl.internal.impl.system.powerstate.PropagatingPowerStateService;
import de.vw.mib.asl.internal.system.PersistableEngineType;
import de.vw.mib.asl.internal.system.SystemAccessor;
import de.vw.mib.asl.internal.system.SystemData;
import de.vw.mib.asl.internal.system.SystemServices;
import de.vw.mib.asl.internal.system.has.SystemHasBridgeImpl;
import de.vw.mib.asl.internal.system.input.gesture.PropagatingSpaceGestureService;
import de.vw.mib.asl.internal.system.transformer.LanguageUpdateDataCollector;
import de.vw.mib.asl.internal.system.util.SystemKeyUtil;
import de.vw.mib.asl.internal.system.util.SystemUtil;
import de.vw.mib.asl.systemcommon.persistence.SystemCommonPersistenceService;
import de.vw.mib.asl.systemcommon.persistence.SystemCommonPersistenceServiceImpl;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.ServiceRegister;
import de.vw.mib.genericevents.ThreadSwitchingTarget;
import de.vw.mib.log4mib.Logger;
import de.vw.mib.threads.AsyncServiceFactory;
import generated.de.vw.mib.asl.internal.ListManager;
import generated.de.vw.mib.asl.internal.system.transformer.SystemCurrentLanguageConfigurationCollector;
import java.util.ArrayList;
import java.util.Calendar;
import org.dsi.ifc.cartimeunitslanguage.ClockDate;
import org.dsi.ifc.cartimeunitslanguage.ClockTime;

public class ASLSystemAPIImpl
implements ASLSystemAPI {
    private final AsyncServiceFactory asyncServiceFactory;
    private final SharedSystemCommonPersistence sharedSystemCommonPersistence;
    private VelocityThresholdService velocityThresholdService;
    private FactorySettingsService factorySettingsService;
    private ArrayList languageData;
    private final PropagatingPowerStateService powerStateService;
    private final PropagatingDateTimeService dateTimeService;
    private final PropagatingSpaceGestureService gestureService;
    private final SystemServices systemServices = SystemServicesProvider.getSystemServices();
    private DriverDistractionPreventionService driverDistractionPreventionService;

    public ASLSystemAPIImpl() {
        SystemCommonPersistenceServiceImpl systemCommonPersistenceServiceImpl = this.createSystemCommonPersistenceService();
        this.asyncServiceFactory = this.systemServices.getAsyncServiceFactory();
        this.sharedSystemCommonPersistence = this.createSharedCommonPersistence(systemCommonPersistenceServiceImpl);
        this.powerStateService = this.systemServices.getPowerStateService();
        this.dateTimeService = this.systemServices.getDateTimeService();
        this.gestureService = this.systemServices.getSpaceGestureService();
    }

    public static void registerIds(GenericEvents genericEvents) {
        ServiceRegister serviceRegister = genericEvents.getServiceRegister();
        serviceRegister.registerService(4300002, 0, 5610, 0, false, true);
        serviceRegister.registerService(4300001, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300077, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300050, 0, 5610, 0, false, true);
        serviceRegister.registerService(4300066, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300075, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300078, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300081, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300080, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300084, 0, 5609, 0, false, true);
        serviceRegister.registerService(4300065, 0, 5610, 0, false, true);
        serviceRegister.registerService(4300089, 0, 5610, 0, false, true);
    }

    public boolean isTimeDateValid() {
        return SystemAccessor.getDateTarget().isTimeDateValid();
    }

    public ClockTime getCurrentTime() {
        return SystemAccessor.getDateTarget().getCurrentTime();
    }

    public byte getCurrentTimeHour() {
        return SystemAccessor.getDateTarget().getCurrentTimeHour();
    }

    public byte getCurrentTimeMinute() {
        return SystemAccessor.getDateTarget().getCurrentTimeMinute();
    }

    public byte getCurrentTimeSecond() {
        return SystemAccessor.getDateTarget().getCurrentTimeSecond();
    }

    public ClockDate getCurrentDate() {
        return SystemAccessor.getDateTarget().getCurrentDate();
    }

    public long getCurrentTimestamp() {
        return SystemAccessor.getDateTarget().getCurrentTimestamp();
    }

    public Calendar getCurrentCalendar(int n) {
        return SystemAccessor.getDateTarget().getCurrentCalendar(n);
    }

    public String getCurrentDateTimeAsString() {
        return SystemAccessor.getDateTarget().getCurrentDateTimeAsString();
    }

    public int getConfiguredDistanceUnit() {
        return SystemAccessor.getUnitsTarget().getConfiguredDistanceUnit();
    }

    public int getTemperatureUnit() {
        return SystemData.getInstance().getTemperatureUnit();
    }

    public int getSpeedUnit() {
        return SystemData.getInstance().getSpeedUnit();
    }

    public int getConfiguredDateFormat() {
        return SystemAccessor.getDateTarget().getConfiguredDateFormat();
    }

    public int getConfiguredTimeFormat() {
        return SystemAccessor.getDateTarget().getConfiguredTimeFormat();
    }

    public int mapValue(int n, int n2, int n3, int n4, int n5) {
        return SystemUtil.mapValue(n, n2, n3, n4, n5);
    }

    public void createAndSubmitHardkeyEvent(int n, int n2) {
        SystemKeyUtil.getInstance().createAndSubmitHardkeyEvent(13, n, n2);
    }

    public void switchPendingDisplayState() {
        SystemAccessor.getPowerManagementTarget().switchPendingDisplayState();
    }

    public void languageDataStart() {
        this.languageData = new ArrayList();
    }

    public void languageDataAdd(String string, boolean bl) {
        this.languageData.add(new LanguageUpdateDataCollector(string, bl));
    }

    public void languageDataEnd() {
        ListManager.getGenericASLList(1718).updateList(this.languageData.toArray(new LanguageUpdateDataCollector[0]));
    }

    public void updateSystemCurrentLanguageConfiguration(int n, String string, String string2, String string3, String string4) {
        Object[] objectArray = (SystemCurrentLanguageConfigurationCollector[])ListManager.getGenericASLList(3624).getDSIObjects();
        objectArray[n].system_current_language_configuration_gui = string;
        objectArray[n].system_current_language_configuration_nav__map = string2;
        objectArray[n].system_current_language_configuration_nav__announcement = string3;
        objectArray[0].system_current_language_configuration_speech = string4;
        ListManager.getGenericASLList(3624).updateList(objectArray);
    }

    public void setXResolution(int n) {
        SystemHasBridgeImpl.getInstance().setPropertyXRes(n);
    }

    public void setYResolution(int n) {
        SystemHasBridgeImpl.getInstance().setPropertyYRes(n);
    }

    public void setExternalApps(boolean bl) {
        SystemAccessor.getFeaturesAndCodingTarget().setExternalApps(bl);
    }

    public int getPrimaryEngineType() {
        return PersistableEngineType.getInstance().getPrimaryEngineType();
    }

    public int getSecondaryEngineType() {
        return PersistableEngineType.getInstance().getSecondaryEngineType();
    }

    public void setClimateECUhasMenuHK(boolean bl) {
        if (this.systemServices.getSystemCommonPersistenceService().loadSystemCommon().isClimateECUhasMenuHK() != bl) {
            this.systemServices.getSystemCommonPersistenceService().loadSystemCommon().setClimateECUhasMenuHK(bl);
            this.systemServices.getConfigManagerDiag().setFeatureFlagValue("ASL.Configuration.isSystem_climateMenuIconVisible", bl);
            this.systemServices.getPropertyManager().valueChangedBoolean(1610080, bl);
            this.systemServices.getPropertyManager().valueChangedBoolean(2110057, bl);
        }
    }

    public void setEngineTypes(int n, int n2) {
        PersistableEngineType.getInstance().setEngineTypes(n, n2);
    }

    public boolean getFeatureFlagValueCombustion() {
        return PersistableEngineType.getInstance().getFeatureFlagValueCombustion();
    }

    public boolean getFeatureFlagValueBEV() {
        return PersistableEngineType.getInstance().getFeatureFlagValueBEV();
    }

    public boolean getFeatureFlagValuePHEV() {
        return PersistableEngineType.getInstance().getFeatureFlagValuePHEV();
    }

    public void setSWaPStatusForApplication(int n, boolean bl) {
        SystemAccessor.getFeaturesAndCodingTarget().setSWaPStatusForApplication(n, bl);
    }

    public void addUnitChangeListener(int n, UnitChangeListener unitChangeListener) {
        UnitChangeListener unitChangeListener2 = (UnitChangeListener)this.asyncServiceFactory.create((Object)unitChangeListener);
        SystemData.getInstance().addUnitChangeListener(n, unitChangeListener2);
    }

    public void addKeyListener(int n, KeyListener keyListener) {
        SystemKeyUtil.getInstance().addKeyListener(0, n, keyListener);
    }

    public void removeKeyListener(int n, KeyListener keyListener) {
        SystemKeyUtil.getInstance().removeKeyListener(0, n, keyListener);
    }

    public void addKeyListener(int n, int n2, KeyListener keyListener) {
        SystemKeyUtil.getInstance().addKeyListener(n, n2, keyListener);
    }

    public void removeKeyListener(int n, int n2, KeyListener keyListener) {
        SystemKeyUtil.getInstance().removeKeyListener(n, n2, keyListener);
    }

    public SharedSystemCommonPersistence getSharedSystemCommonPersistence() {
        return this.sharedSystemCommonPersistence;
    }

    public VelocityThresholdService getVelocityThresholdService() {
        if (this.velocityThresholdService == null) {
            this.velocityThresholdService = this.createVelocityThresholdService();
        }
        return this.velocityThresholdService;
    }

    public FactorySettingsService getFactorySettingsService() {
        if (this.factorySettingsService == null) {
            this.factorySettingsService = this.createFactorySettingsService(this.getFactoryResetService());
        }
        return this.factorySettingsService;
    }

    public PowerStateService getPowerStateService() {
        return this.powerStateService;
    }

    public ValetParkingService getValetParkingService() {
        return this.systemServices.getValetParkingService();
    }

    public AbtFeatureService getAbtFeatureService() {
        return SystemServicesProvider.getSystemServices().getAbtFeatureServiceImpl();
    }

    public FactoryResetService getFactoryResetService() {
        return this.systemServices.getFactoryResetService();
    }

    public SystemStateService getSystemStateService() {
        return SystemServicesProvider.getSystemServices().getSystemStateService();
    }

    public ProximityService getProximityService() {
        return SystemServicesProvider.getSystemServices().getProximityService();
    }

    public DateTimeService getDateTimeService() {
        return this.dateTimeService;
    }

    public DayNightService getDayNightService() {
        return this.systemServices.getDayNightService();
    }

    public SpaceGestureService getSpaceGestureService() {
        return this.gestureService;
    }

    public UserInteractionLockService getUserInteractionLockService() {
        return this.systemServices.getUserInteractionLockService();
    }

    public ClampSignalService getClampSignalService() {
        return this.systemServices.getClampSignalService();
    }

    private FactorySettingsServiceImpl createFactorySettingsService(FactoryResetService factoryResetService) {
        return new FactorySettingsServiceImpl(factoryResetService);
    }

    private SharedSystemCommonPersistenceImpl createSharedCommonPersistence(SystemCommonPersistenceService systemCommonPersistenceService) {
        return new SharedSystemCommonPersistenceImpl(systemCommonPersistenceService);
    }

    private SystemCommonPersistenceServiceImpl createSystemCommonPersistenceService() {
        return SystemCommonPersistenceServiceImpl.getInstance();
    }

    private VelocityThresholdServiceImpl createVelocityThresholdService() {
        SystemServices systemServices = SystemServicesProvider.getSystemServices();
        DSIProxy dSIProxy = systemServices.getDsiProxy();
        Logger logger = systemServices.getAsl1Logger();
        return new VelocityThresholdServiceImpl(dSIProxy, this.asyncServiceFactory, logger);
    }

    public DriverDistractionPreventionService getDriverDistractionPreventionService() {
        if (this.driverDistractionPreventionService == null) {
            this.driverDistractionPreventionService = this.createDriverDistractionPreventionService();
        }
        return this.driverDistractionPreventionService;
    }

    private DriverDistractionPreventionService createDriverDistractionPreventionService() {
        SystemServices systemServices = SystemServicesProvider.getSystemServices();
        DSIProxy dSIProxy = systemServices.getDsiProxy();
        Logger logger = systemServices.getAsl1Logger();
        ThreadSwitchingTarget threadSwitchingTarget = systemServices.getThreadSwitcher();
        ASLCarVehicleAPI aSLCarVehicleAPI = systemServices.getAslCarVehicleApi();
        ASLDiagnosisAPI aSLDiagnosisAPI = systemServices.getAslDiagnosisApi();
        ClampSignalService clampSignalService = systemServices.getClampSignalService();
        DdpInfoCollector ddpInfoCollector = new DdpInfoCollector(logger, dSIProxy, aSLCarVehicleAPI, aSLDiagnosisAPI, clampSignalService);
        return new DriverDistractionPreventionServiceImpl(logger, threadSwitchingTarget, ddpInfoCollector);
    }

    public StageContentRequestProcessor getStageContentRequestProcessor() {
        return this.systemServices.getStageContentRequestProcessor();
    }

    public ContentIdValidator getContentIdValidator() {
        return this.systemServices.getContentIdValidator();
    }

    public EmergencyAnnouncementService getEmergencyAnnouncementService() {
        return this.systemServices.getEmergencyAnnouncementService();
    }

    static {
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300010);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300023);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300013);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300014);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300015);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300016);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300017);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300018);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300019);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300020);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300021);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300011);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300022);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300012);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300024);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300026);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5608, (int)4300025);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5602, (int)4300057);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5602, (int)4300059);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5607, (int)4300048);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5600, (int)4300006);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5600, (int)4300051);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5600, (int)4300056);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300058, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300061);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300062, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300083, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300085);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300090);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300091);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5601, (int)4300068);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5601, (int)4300067);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5601, (int)4300041);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5609, (int)4200001);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5609, (int)4200002);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)4300023);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743155);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743204);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743205);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743201);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743202);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743195);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743196);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743174);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743163);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)0x40000545);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743162);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)0x40000544);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743161);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743171);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743160);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743170);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)1073743159);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)4300062);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5600, (int)4300004);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)4300023);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)1073743197);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)1073743203);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)1073743210);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)1073743182);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)1073743181);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)1073743199);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)0x40000540);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)1075841827);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5607, (int)4300004);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)4300023);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)4300057);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)4300062);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1073743156);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1073743175);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1400026);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1073743200);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1073744318);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1073744319);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1073743207);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1073744571);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1075841842);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5602, (int)1075841843);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5608, (int)4300025);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5608, (int)1073743166);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5608, (int)1073743167);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5601, (int)1073743176);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5601, (int)1073743177);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5601, (int)1073743157);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5601, (int)1073743158);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5601, (int)1073743185);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5601, (int)0x40000554);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300023);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300052);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300061);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300062);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)1073743198);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)1073743193);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)1075841857);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300085);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300090);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300091);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)1075841825);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5603, (int)4300083);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5604, (int)1073743183);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5604, (int)1073743179);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5604, (int)0x40000555);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5604, (int)1073743194);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5604, (int)1073743180);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5609, (int)4300062);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5609, (int)1200004);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5609, (int)1073744385);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5609, (int)1073744386);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5609, (int)1073744419);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5609, (int)4200001);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5609, (int)4300088);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5609, (int)4300087, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5610, (int)4300023);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5610, (int)1073743208);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5610, (int)1073743191);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5610, (int)1073742239);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5610, (int)1073742242);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5611, (int)1073744328);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5611, (int)1073744330);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5611, (int)1073744329);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5611, (int)1073744439);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5612, (int)4300023);
        PreRegisteredIds.addServiceOrObserverToArray((int)2, (int)5612, (int)4300062);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300054, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300053, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300042, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300055, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300032, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5600, (int)4300052, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5602, (int)4300038, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5610, (int)4300007, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5610, (int)4300063, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5610, (int)4300082, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300004, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300005, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300003, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300079, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300092, (boolean)true);
        PreRegisteredIds.addServiceOrObserverToArray((int)0, (int)5603, (int)4300093, (boolean)true);
    }
}
