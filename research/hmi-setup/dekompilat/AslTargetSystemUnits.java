/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.ASLPropertyManager
 *  de.vw.mib.asl.api.system.factoryreset.AbstractFactoryResetParticipant
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetCallback
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetComponents
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetParticipant
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetService
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory
 *  de.vw.mib.asl.framework.internal.framework.AbstractASLTarget
 *  de.vw.mib.asl.framework.internal.framework.ServiceManager
 *  de.vw.mib.asl.internal.impl.system.SystemServicesProvider
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.ServiceRegister
 *  de.vw.mib.genericevents.Target
 *  org.dsi.ifc.base.DSIListener
 */
package de.vw.mib.asl.internal.system;

import de.vw.mib.asl.ASLPropertyManager;
import de.vw.mib.asl.api.car.ASLCarFactory;
import de.vw.mib.asl.api.system.factoryreset.AbstractFactoryResetParticipant;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetCallback;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetComponents;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetParticipant;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetService;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory;
import de.vw.mib.asl.framework.internal.framework.AbstractASLTarget;
import de.vw.mib.asl.framework.internal.framework.ServiceManager;
import de.vw.mib.asl.internal.impl.system.SystemServicesProvider;
import de.vw.mib.asl.internal.system.AslTargetSystemFeaturesAndCoding;
import de.vw.mib.asl.internal.system.AstaUpdater;
import de.vw.mib.asl.internal.system.SystemAccessor;
import de.vw.mib.asl.internal.system.SystemData;
import de.vw.mib.asl.internal.system.SystemServices;
import de.vw.mib.asl.internal.system.has.SystemHasBridgeImpl;
import de.vw.mib.asl.internal.system.persistence.PersistenceUnitChangeListener;
import de.vw.mib.asl.internal.system.util.SystemUtil;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.ServiceRegister;
import de.vw.mib.genericevents.Target;
import org.dsi.ifc.base.DSIListener;
import org.dsi.ifc.cartimeunitslanguage.ClockDate;
import org.dsi.ifc.cartimeunitslanguage.ClockDayLightSavingData;
import org.dsi.ifc.cartimeunitslanguage.ClockGPSSyncData;
import org.dsi.ifc.cartimeunitslanguage.ClockSources;
import org.dsi.ifc.cartimeunitslanguage.ClockTime;
import org.dsi.ifc.cartimeunitslanguage.ClockViewOptions;
import org.dsi.ifc.cartimeunitslanguage.DSICarTimeUnitsLanguage;
import org.dsi.ifc.cartimeunitslanguage.DSICarTimeUnitsLanguageListener;
import org.dsi.ifc.cartimeunitslanguage.UTCOffset;
import org.dsi.ifc.cartimeunitslanguage.UnitmasterSupportedConsumptionUnits;
import org.dsi.ifc.cartimeunitslanguage.UnitmasterViewOptions;

public final class AslTargetSystemUnits
extends AbstractASLTarget
implements DSICarTimeUnitsLanguageListener {
    private static final String LOGGING_DELIM = "[AslTargetSystemUnits] ";
    private DSICarTimeUnitsLanguage dsiCarTimeUnits;
    private boolean clamp15State = false;
    private final SystemData systemData = SystemData.getInstance();
    private boolean unitMasterFactoryResetAllowed = false;
    private boolean unitsMenuAvailable = true;
    private int collectedViewOptionReasons = 2;
    static Class class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguage;
    static Class class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguageListener;

    public AslTargetSystemUnits(GenericEvents genericEvents, int n, String string) throws Exception {
        super(genericEvents, n, string);
        SystemAccessor.setUnitsTarget(this);
    }

    public AslTargetSystemUnits(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
        SystemAccessor.setUnitsTarget(this);
    }

    public int getSubClassifier() {
        return 2048;
    }

    public void gotEvent(EventGeneric eventGeneric) throws Exception {
        switch (eventGeneric.getReceiverEventId()) {
            case 106: {
                this.processPowerOn();
                break;
            }
            case 4300004: {
                this.clamp15State = eventGeneric.getBoolean(0);
                this.updateUnitsMenuAvailabilityReason();
                break;
            }
            case 1073743197: {
                this.processAslDownToggleDistanceUnit();
                break;
            }
            case 1073743203: {
                this.processAslDownToggleTemperatureUnit();
                break;
            }
            case 1073743210: {
                this.processAslDownVolumeUnit(eventGeneric.getInt(0));
                break;
            }
            case 1073743182: {
                this.processAslDownPressureUnit(eventGeneric.getInt(0));
                break;
            }
            case 1073743181: {
                this.processAslDownPetrolConsumptionUnit(eventGeneric.getInt(0));
                break;
            }
            case 1073743199: {
                this.processAslDownToggleSpeedUnit();
                break;
            }
            case 0x40000540: {
                this.processAslDownGasConsumptionUnit(eventGeneric.getInt(0));
                break;
            }
            case 1075841827: {
                this.processAslDownElectroConsumptionUnit(eventGeneric.getInt(0));
                break;
            }
            case 1075841841: {
                this.processAslDownAstaWeightUnit(eventGeneric.getInt(0));
                break;
            }
        }
    }

    public int getConfiguredDistanceUnit() {
        return this.systemData.getDistanceUnit();
    }

    public int getDefaultTargetId() {
        return 5607;
    }

    public void asyncException(int n, String string, int n2) {
        this.warn().append(LOGGING_DELIM).append("DSICarTimeUnitsLanguage-ASYNC:ErrorCode[").append(n).append("] Text:'").append(string).append("' RequestId[").append(n2).append("]").log();
    }

    public void updateUnitmasterViewOptions(UnitmasterViewOptions unitmasterViewOptions, int n) {
        if (this.isTraceEnabled()) {
            this.trace().append(LOGGING_DELIM).append("updateUnitmasterViewOptions").log();
            this.trace().append(" distanceUnit ").append((Object)unitmasterViewOptions.distanceUnit).log();
            this.trace().append(" speedUnit ").append((Object)unitmasterViewOptions.speedUnit).log();
            this.trace().append(" pressureUnit ").append((Object)unitmasterViewOptions.pressureUnit).log();
            this.trace().append(" temperatureUnit ").append((Object)unitmasterViewOptions.temperatureUnit).log();
            this.trace().append(" volumeUnit ").append((Object)unitmasterViewOptions.volumeUnit).log();
            this.trace().append(" consumptionPetrolUnit ").append((Object)unitmasterViewOptions.consumptionPetrolUnit).log();
            this.trace().append(" consumptionGasUnit ").append((Object)unitmasterViewOptions.consumptionGasUnit).log();
            this.trace().append(" consumptionElectricUnit ").append((Object)unitmasterViewOptions.consumptionElectricUnit).log();
            this.trace().append(" umSetFactoryDefault ").append((Object)unitmasterViewOptions.umSetFactoryDefault).log();
        }
        this.collectedViewOptionReasons = 0;
        boolean bl = unitmasterViewOptions.distanceUnit.state != 0;
        boolean bl2 = unitmasterViewOptions.distanceUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)1662, (boolean)bl);
        AslTargetSystemUnits.writeBooleanToDatapool((int)1663, (boolean)bl2);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.distanceUnit.reason);
        boolean bl3 = unitmasterViewOptions.speedUnit.state != 0;
        boolean bl4 = unitmasterViewOptions.speedUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)1694, (boolean)bl3);
        AslTargetSystemUnits.writeBooleanToDatapool((int)1695, (boolean)bl4);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.speedUnit.reason);
        boolean bl5 = unitmasterViewOptions.pressureUnit.state != 0;
        boolean bl6 = unitmasterViewOptions.pressureUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)1682, (boolean)bl5);
        AslTargetSystemUnits.writeBooleanToDatapool((int)1683, (boolean)bl6);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.pressureUnit.reason);
        boolean bl7 = unitmasterViewOptions.temperatureUnit.state != 0;
        boolean bl8 = unitmasterViewOptions.temperatureUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)1699, (boolean)bl7);
        AslTargetSystemUnits.writeBooleanToDatapool((int)1700, (boolean)bl8);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.temperatureUnit.reason);
        boolean bl9 = unitmasterViewOptions.volumeUnit.state != 0;
        boolean bl10 = unitmasterViewOptions.volumeUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)1716, (boolean)bl9);
        AslTargetSystemUnits.writeBooleanToDatapool((int)1717, (boolean)bl10);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.volumeUnit.reason);
        boolean bl11 = unitmasterViewOptions.consumptionPetrolUnit.state != 0;
        boolean bl12 = unitmasterViewOptions.consumptionPetrolUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)1679, (boolean)bl11);
        AslTargetSystemUnits.writeBooleanToDatapool((int)1668, (boolean)bl12);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.consumptionPetrolUnit.reason);
        boolean bl13 = unitmasterViewOptions.consumptionGasUnit.state != 0;
        boolean bl14 = unitmasterViewOptions.consumptionGasUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)1666, (boolean)bl13);
        AslTargetSystemUnits.writeBooleanToDatapool((int)1667, (boolean)bl14);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.consumptionGasUnit.reason);
        boolean bl15 = unitmasterViewOptions.consumptionElectricUnit.state != 0;
        boolean bl16 = unitmasterViewOptions.consumptionElectricUnit.state != 1;
        AslTargetSystemUnits.writeBooleanToDatapool((int)2110008, (boolean)bl15);
        AslTargetSystemUnits.writeBooleanToDatapool((int)2110007, (boolean)bl16);
        this.collectedViewOptionReasons |= SystemUtil.collectReason(unitmasterViewOptions.consumptionElectricUnit.reason);
        this.unitsMenuAvailable = bl || bl3 || bl5 || bl7 || bl9 || bl11 || bl13 || bl15;
        this.updateUnitsMenuAvailability();
        boolean bl17 = bl2 || bl4 || bl6 || bl8 || bl10 || bl12 || bl14 || bl16;
        AslTargetSystemUnits.writeBooleanToDatapool((int)10107, (boolean)bl17);
        this.updateUnitsMenuAvailabilityReason();
        this.unitMasterFactoryResetAllowed = unitmasterViewOptions.umSetFactoryDefault.state == 2;
        if (this.isTraceEnabled()) {
            this.trace().append(LOGGING_DELIM).append("updateUnitmasterViewOptions umConfiguration:").log();
            if (unitmasterViewOptions.umConfiguration != null) {
                UnitmasterSupportedConsumptionUnits unitmasterSupportedConsumptionUnits = unitmasterViewOptions.umConfiguration.supportedConsumptionUnits;
                this.trace().append(LOGGING_DELIM).append("supportedConsumptionUnits kWhPerMiles: ").append(unitmasterSupportedConsumptionUnits.kWhPerMiles).append(" milesPerKg: ").append(unitmasterSupportedConsumptionUnits.milesPerKg).append(" milesPerM3: ").append(unitmasterSupportedConsumptionUnits.milesPerM3).append(" mpgeUS: ").append(unitmasterSupportedConsumptionUnits.mpgeUS).log();
            } else {
                this.trace().append(LOGGING_DELIM).append("umConfiguration is null").log();
            }
        }
    }

    public void updateMenuLanguage(int n, int n2) {
    }

    public void updateTemperatureUnit(int n, int n2) {
        int n3 = -1;
        if (1 == n) {
            n3 = 1;
        } else if (0 == n) {
            n3 = 0;
        }
        if (n3 != -1 && n3 != this.systemData.getTemperatureUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)1592, (int)n3);
            this.systemData.setTemperatureUnit(n3);
            SystemHasBridgeImpl.getInstance().setPropertyTemperatureUnit(n3);
        }
        SystemAccessor.getGeneralTarget().updateOutsideTemperature();
    }

    public void updateDistanceUnit(int n, int n2) {
        int n3 = -1;
        if (n == 1) {
            n3 = 1;
        } else if (n == 0) {
            n3 = 0;
        }
        if (n3 != -1) {
            if (n3 != this.systemData.getDistanceUnit()) {
                AslTargetSystemUnits.writeIntegerToDatapool((int)1584, (int)n3);
                this.systemData.setDistanceUnit(n3);
                SystemHasBridgeImpl.getInstance().setPropertyDistanceUnit(n3);
            }
            this.triggerDistanceUnitChanged();
        }
    }

    public void updateSpeedUnit(int n, int n2) {
        int n3 = -1;
        if (n == 0) {
            n3 = 0;
        } else if (n == 1) {
            n3 = 1;
        }
        if (n3 != -1 && n3 != this.systemData.getSpeedUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)1590, (int)n3);
            this.systemData.setSpeedUnit(n3);
            SystemHasBridgeImpl.getInstance().setPropertySpeedUnit(n3);
        }
    }

    public void updatePressureUnit(int n, int n2) {
        int n3 = -1;
        switch (n) {
            case 2: {
                n3 = 0;
                break;
            }
            case 0: {
                n3 = 1;
                break;
            }
            case 1: {
                n3 = 2;
                break;
            }
        }
        if (n3 != -1 && n3 != this.systemData.getPressureUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)1588, (int)n3);
            this.systemData.setPressureUnit(n3);
            SystemHasBridgeImpl.getInstance().setPropertyPressureUnit(n3);
        }
    }

    public void updateVolumeUnit(int n, int n2) {
        int n3 = -1;
        switch (n) {
            case 3: {
                n3 = 2;
                break;
            }
            case 4: {
                n3 = 1;
                break;
            }
            case 2: {
                n3 = 0;
                break;
            }
        }
        if (n3 != -1 && n3 != this.systemData.getVolumeUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)1596, (int)n3);
            this.systemData.setVolumeUnit(n3);
        }
    }

    public void updateConsumptionPetrolUnit(int n, int n2) {
        int n3 = -1;
        switch (n) {
            case 3: {
                n3 = 3;
                break;
            }
            case 4: {
                n3 = 2;
                break;
            }
            case 0: {
                n3 = 0;
                break;
            }
            case 1: {
                n3 = 1;
                break;
            }
        }
        if (n3 != -1 && n3 != this.systemData.getPetrolConsumptionUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)1587, (int)n3);
            this.systemData.setPetrolConsumptionUnit(n3);
            SystemHasBridgeImpl.getInstance().setPropertyLiquidConsumptionUnit(n3);
        }
    }

    public void updateConsumptionGasUnit(int n, int n2) {
        int n3 = -1;
        switch (n) {
            case 6: {
                n3 = 0;
                break;
            }
            case 7: {
                n3 = 1;
                break;
            }
            case 9: {
                n3 = 2;
                break;
            }
            case 10: {
                n3 = 3;
                break;
            }
            case 23: {
                break;
            }
            case 24: {
                break;
            }
        }
        if (n3 != -1 && n3 != this.systemData.getGasConsumptionUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)1585, (int)n3);
            this.systemData.setGasConsumptionUnit(n3);
        }
    }

    public void updateConsumptionElectricUnit(int n, int n2) {
        int n3 = -1;
        switch (n) {
            case 18: {
                n3 = 0;
                break;
            }
            case 19: {
                n3 = 1;
                break;
            }
            case 21: {
                n3 = 2;
                break;
            }
        }
        if (n3 != -1 && n3 != this.systemData.getElectricConsumptionUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)2110009, (int)n3);
            this.systemData.setElectricConsumptionUnit(n3);
        }
    }

    public void updateClockFormat(int n, int n2) {
    }

    public void updateDateFormat(int n, int n2) {
    }

    public void updateClockViewOptions(ClockViewOptions clockViewOptions, int n) {
    }

    public void updateClockDate(ClockDate clockDate, int n) {
    }

    public void updateClockTime(ClockTime clockTime, int n) {
    }

    public void updateClockSource(int n, int n2) {
    }

    public void updateClockDayLightSaving(boolean bl, int n) {
    }

    public void updateClockDayLightSavingData(ClockDayLightSavingData clockDayLightSavingData, int n) {
    }

    public void updateClockTimeZoneOffset(float f, int n) {
    }

    public void updateClockTimeSourcesAvailable(ClockSources clockSources, int n) {
    }

    public void updateClockGPSSyncData(ClockGPSSyncData clockGPSSyncData, int n) {
    }

    public void acknowledgeUmSetFactoryDefault(boolean bl) {
        if (this.isTraceEnabled()) {
            this.trace().append(LOGGING_DELIM).append("acknowledgeUmSetFactoryDefault: ").append(bl).log();
        }
    }

    public void updateUTCOffset(UTCOffset uTCOffset, int n) {
    }

    public void updateSkin(int n, int n2) {
    }

    public void updateWeightUnit(int n, int n2) {
        int n3 = -1;
        switch (n) {
            case 0: {
                n3 = 0;
                break;
            }
            case 1: {
                n3 = 1;
                break;
            }
        }
        if (n3 != -1 && n3 != this.systemData.getAstaWeightUnit()) {
            AslTargetSystemUnits.writeIntegerToDatapool((int)2110040, (int)n3);
            this.systemData.setAstaWeightUnit(n3);
        }
    }

    void processRevertSystemUnits() {
        if (this.isTraceEnabled()) {
            this.trace().append(LOGGING_DELIM).append("processRevertSystemUnits").log();
        }
        if (this.unitMasterFactoryResetAllowed) {
            this.dsiCarTimeUnits.setUmSetFactoryDefault();
        }
    }

    private void processAslDownGasConsumptionUnit(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 6;
                break;
            }
            case 1: {
                n2 = 7;
                break;
            }
            case 2: {
                n2 = 9;
                break;
            }
            case 3: {
                n2 = 10;
                break;
            }
            case 4: {
                n2 = 23;
                break;
            }
            case 5: {
                n2 = 24;
                break;
            }
            default: {
                n2 = -1;
                this.error().append(LOGGING_DELIM).append("processAslDownGasConsumptionUnit, unknown unit value: ").append(n).log();
            }
        }
        if (n2 != -1) {
            this.dsiCarTimeUnits.setConsumptionGasUnit(n2);
        }
    }

    private void processAslDownPetrolConsumptionUnit(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 0;
                break;
            }
            case 1: {
                n2 = 1;
                break;
            }
            case 2: {
                n2 = 4;
                break;
            }
            case 3: {
                n2 = 3;
                break;
            }
            default: {
                n2 = -1;
                this.error().append(LOGGING_DELIM).append("processAslDownPetrolConsumptionUnit, unknown unit value: ").append(n).log();
            }
        }
        if (n2 != -1) {
            this.dsiCarTimeUnits.setConsumptionPetrolUnit(n2);
        }
    }

    private void processAslDownAstaWeightUnit(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 0;
                break;
            }
            case 1: {
                n2 = 1;
                break;
            }
            default: {
                n2 = -1;
                this.error().append(LOGGING_DELIM).append("processAslDownAstaWeightUnit, unknown unit value: ").append(n).log();
            }
        }
        if (n2 != -1) {
            this.dsiCarTimeUnits.setWeightUnit(n2);
        }
    }

    private void processAslDownElectroConsumptionUnit(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 18;
                break;
            }
            case 1: {
                n2 = 19;
                break;
            }
            case 2: {
                n2 = 21;
                break;
            }
            default: {
                n2 = -1;
                this.error().append(LOGGING_DELIM).append("processAslDownElectroConsumptionUnit, unknown unit value: ").append(n).log();
            }
        }
        if (n2 != -1) {
            this.dsiCarTimeUnits.setConsumptionElectricUnit(n2);
        }
    }

    private void processAslDownPressureUnit(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 2;
                break;
            }
            case 1: {
                n2 = 0;
                break;
            }
            case 2: {
                n2 = 1;
                break;
            }
            default: {
                n2 = -1;
                this.error().append(LOGGING_DELIM).append("processAslDownPressureUnit, unknown unit value: ").append(n).log();
            }
        }
        if (n2 != -1) {
            this.dsiCarTimeUnits.setPressureUnit(n2);
        }
    }

    private void processAslDownToggleDistanceUnit() {
        int n = this.systemData.isDistanceUnitKm() ? 1 : 0;
        this.dsiCarTimeUnits.setDistanceUnit(n);
    }

    private void processAslDownToggleSpeedUnit() {
        int n = this.systemData.isSpeedUnitKmph() ? 1 : 0;
        this.dsiCarTimeUnits.setSpeedUnit(n);
    }

    private void processAslDownToggleTemperatureUnit() {
        int n = this.systemData.isTemperatureUnitCelsius() ? 1 : 0;
        this.dsiCarTimeUnits.setTemperatureUnit(n);
    }

    private void processAslDownVolumeUnit(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 2;
                break;
            }
            case 1: {
                n2 = 4;
                break;
            }
            case 2: {
                n2 = 3;
                break;
            }
            default: {
                this.error().append(LOGGING_DELIM).append("processAslDownVolumeUnit, unknown unit value: ").append(n).log();
                n2 = 2;
            }
        }
        this.dsiCarTimeUnits.setVolumeUnit(n2);
    }

    private void processPowerOn() {
        if (!ASLStartupv7rFactory.getStartupv7rApi().isNonCustomerSwdlIsInProgress()) {
            if (this.isTraceEnabled()) {
                this.trace().append(LOGGING_DELIM).append("processPowerOn").log();
            }
            SystemServices systemServices = SystemServicesProvider.getSystemServices();
            new PersistenceUnitChangeListener(systemServices).registerUnitChangeListener();
            this.setServiceAndNotificationForCarTimeUnitsLanguage();
            this.registerBordComputerUpdater();
            this.registerFactoryResetParticipant();
            this.addObserviers();
        }
    }

    private void addObserviers() {
        ServiceRegister serviceRegister = SystemServicesProvider.getSystemServices().getServiceRegister();
        serviceRegister.addObserver(1075841841, this.getTargetId());
    }

    private void registerFactoryResetParticipant() {
        FactoryResetService factoryResetService = SystemServicesProvider.getSystemServices().getFactoryResetService();
        AbstractFactoryResetParticipant abstractFactoryResetParticipant = new AbstractFactoryResetParticipant(this){
            private final AslTargetSystemUnits this$0;
            {
                this.this$0 = aslTargetSystemUnits;
            }

            public void reset(FactoryResetCallback factoryResetCallback, int n) {
                this.this$0.processRevertSystemUnits();
                factoryResetCallback.notifyResetDone();
            }
        };
        factoryResetService.addParticipant((FactoryResetParticipant)abstractFactoryResetParticipant, FactoryResetComponents.SYSTEM);
    }

    private void registerBordComputerUpdater() {
        ASLPropertyManager aSLPropertyManager = SystemServicesProvider.getSystemServices().getPropertyManager();
        ASLCarFactory.getCarApi().getCarBordComputerAPI().addServiceListener(new AstaUpdater(aSLPropertyManager));
    }

    private void setServiceAndNotificationForCarTimeUnitsLanguage() {
        if (this.isTraceEnabled()) {
            this.trace().append(LOGGING_DELIM).append("setServiceAndNotificationForCarTimeUnitsLanguage").log();
        }
        DSIProxy dSIProxy = SystemServicesProvider.getSystemServices().getDsiProxy();
        this.dsiCarTimeUnits = (DSICarTimeUnitsLanguage)dSIProxy.getService((Target)this, class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguage == null ? (class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguage = AslTargetSystemUnits.class$("org.dsi.ifc.cartimeunitslanguage.DSICarTimeUnitsLanguage")) : class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguage);
        dSIProxy.addResponseListener((Target)this, class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguageListener == null ? (class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguageListener = AslTargetSystemUnits.class$("org.dsi.ifc.cartimeunitslanguage.DSICarTimeUnitsLanguageListener")) : class$org$dsi$ifc$cartimeunitslanguage$DSICarTimeUnitsLanguageListener, (DSIListener)this);
        this.dsiCarTimeUnits.setNotification(new int[]{13, 17, 22, 12, 16, 18, 15, 14, 10, 24}, this);
    }

    private void updateUnitsMenuAvailabilityReason() {
        AslTargetSystemUnits.writeIntegerToDatapool((int)10110, (int)SystemUtil.getRelevantReason(this.collectedViewOptionReasons, this.clamp15State));
    }

    void triggerDistanceUnitChanged() {
        if (SystemAccessor.getGeneralTarget().isNaviTargetReady()) {
            if (this.isTraceEnabled()) {
                this.trace().append(LOGGING_DELIM).append("unitmasterDistanceUnitChanged, trigger ASLSystemServiceIds.DISTANCEUNIT_CHANGED").log();
            }
            int n = this.systemData.getDistanceUnit();
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(this.getTargetId());
            eventGeneric.setInt(0, n);
            this.triggerObserver(4300048, eventGeneric);
        }
    }

    void updateUnitsMenuAvailability() {
        AslTargetSystemFeaturesAndCoding aslTargetSystemFeaturesAndCoding = SystemAccessor.getFeaturesAndCodingTarget();
        if (aslTargetSystemFeaturesAndCoding.isTableCarFunctionsAdaptationAlreadyRead()) {
            AslTargetSystemUnits.writeBooleanToDatapool((int)1711, (aslTargetSystemFeaturesAndCoding.isUnitMasterDisplayActivated() && this.unitsMenuAvailable ? 1 : 0) != 0);
        }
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
