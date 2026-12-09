/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.internal.framework.AbstractASLTarget
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.Target
 *  org.dsi.ifc.base.DSIListener
 *  org.dsi.ifc.carcomfort.DSICarComfort
 *  org.dsi.ifc.carcomfort.DSICarComfortListener
 *  org.dsi.ifc.carcomfort.DoorLockingComfortOpenSettings
 *  org.dsi.ifc.carcomfort.DoorLockingRearBlind
 *  org.dsi.ifc.carcomfort.DoorLockingTheftWarningSettings
 *  org.dsi.ifc.carcomfort.DoorLockingViewOptions
 */
package de.vw.mib.asl.internal.car.comfort;

import de.vw.mib.asl.framework.internal.framework.AbstractASLTarget;
import de.vw.mib.asl.internal.car.ASLCarContainer;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.Target;
import org.dsi.ifc.base.DSIListener;
import org.dsi.ifc.carcomfort.DSICarComfort;
import org.dsi.ifc.carcomfort.DSICarComfortListener;
import org.dsi.ifc.carcomfort.DoorLockingComfortOpenSettings;
import org.dsi.ifc.carcomfort.DoorLockingRearBlind;
import org.dsi.ifc.carcomfort.DoorLockingTheftWarningSettings;
import org.dsi.ifc.carcomfort.DoorLockingViewOptions;

public class HsmTargetCarOpenClose
extends AbstractASLTarget {
    private DSICarComfort dsiCarComfort;
    private DSICarComfortListener dsiCarComfortListener;
    private DoorLockingComfortOpenSettings comfortOpenWindowSettings;
    private boolean OPENCLOSE_AUTOLOCK_ACTIVESTATE;
    private boolean OPENCLOSE_AUTOTRUNKOPENING_ACTIVESTATE;
    private boolean OPENCLOSE_AUTOUNLOCK_ACTIVESTATE;
    private boolean OPENCLOSE_RAINPROTECTION_ACTIVESTATE;
    private boolean OPENCLOSE_THEFT_PROTECTION;
    private boolean OPENCLOSE_BOOT_COVER;
    private boolean isEasyEntryActive;
    private static final int NUMBER_OF_WINDOW = 4;
    private boolean isWindowAutoClose;
    private DoorLockingTheftWarningSettings theftWarningSettings;
    static Class class$org$dsi$ifc$carcomfort$DSICarComfort;
    static Class class$org$dsi$ifc$carcomfort$DSICarComfortListener;

    public HsmTargetCarOpenClose(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
    }

    public int getSubClassifier() {
        return 0x1000000;
    }

    public int getDefaultTargetId() {
        return 1200014;
    }

    private void registerOnModelEvents() {
        this.addObservers(new int[]{1073744919, 1073744917, 1073744918, 1073744922, 1073744924, 1073744920, 1073744921, 2100004, 1073744923, 1073745180, 1073745184, 1073745185, 1073745236, 1073745235});
    }

    private void registerOnCarComfort() {
        this.dsiCarComfort.setNotification(new int[]{14, 8, 13, 19, 11, 15, 18, 9, 28, 65, 12, 5, 84, 20}, (DSIListener)this.dsiCarComfortListener);
    }

    public void gotEvent(EventGeneric eventGeneric) throws Exception {
        if (this.isTraceEnabled()) {
            this.trace().append("Event for CarOpenClose: ").append(eventGeneric.getReceiverEventId()).log();
        }
        switch (eventGeneric.getReceiverEventId()) {
            case 106: {
                this.dsiCarComfort = (DSICarComfort)ASLCarContainer.getInstance().getDSIProxy().getService((Target)this, class$org$dsi$ifc$carcomfort$DSICarComfort == null ? (class$org$dsi$ifc$carcomfort$DSICarComfort = HsmTargetCarOpenClose.class$("org.dsi.ifc.carcomfort.DSICarComfort")) : class$org$dsi$ifc$carcomfort$DSICarComfort);
                this.dsiCarComfortListener = (DSICarComfortListener)ASLCarContainer.getInstance().getAdapterFactory().createDSIListenerMethodAdapter((Target)this, class$org$dsi$ifc$carcomfort$DSICarComfortListener == null ? (class$org$dsi$ifc$carcomfort$DSICarComfortListener = HsmTargetCarOpenClose.class$("org.dsi.ifc.carcomfort.DSICarComfortListener")) : class$org$dsi$ifc$carcomfort$DSICarComfortListener);
                this.comfortOpenWindowSettings = new DoorLockingComfortOpenSettings();
                this.theftWarningSettings = new DoorLockingTheftWarningSettings();
                this.registerOnModelEvents();
                this.registerOnCarComfort();
                this.initDefaultValues();
                break;
            }
            case 2100004: {
                this.evaluateComfortOpenSettings();
                break;
            }
            case 1073744919: {
                this.toggleAutoLock(!this.OPENCLOSE_AUTOLOCK_ACTIVESTATE);
                break;
            }
            case 1073744917: {
                this.toggleComfortOpen(eventGeneric.getInt(0));
                break;
            }
            case 1073744918: {
                this.toggleManualUnlock(eventGeneric.getInt(0));
                break;
            }
            case 1073744922: {
                this.toggleAutoTrunkOpening(!this.OPENCLOSE_AUTOTRUNKOPENING_ACTIVESTATE);
                break;
            }
            case 1073744924: {
                this.toggleRainClosing(!this.OPENCLOSE_RAINPROTECTION_ACTIVESTATE);
                break;
            }
            case 1073744920: {
                this.toggleAutoUnlock(!this.OPENCLOSE_AUTOUNLOCK_ACTIVESTATE);
                break;
            }
            case 1073744921: {
                this.toggleTheftProtection(!this.OPENCLOSE_THEFT_PROTECTION);
                break;
            }
            case 1073744923: {
                this.comfortOpenWindowSettings.rearBlind = !this.OPENCLOSE_BOOT_COVER;
                this.dsiCarComfort.setDoorLockingComfortOpenSettings(this.comfortOpenWindowSettings);
                break;
            }
            case 1073745180: {
                this.dsiCarComfort.setEasyEntrySteeringColumn(!this.isEasyEntryActive);
                break;
            }
            case 1073745184: {
                this.dsiCarComfort.setDoorLockingWindowAutoClose(!this.isWindowAutoClose);
                break;
            }
            case 1073745185: {
                this.theftWarningSettings.interior = !this.theftWarningSettings.interior;
                this.dsiCarComfort.setDoorLockingTheftWarningSettings(this.theftWarningSettings);
                break;
            }
            case 1073745236: {
                DoorLockingRearBlind doorLockingRearBlind = new DoorLockingRearBlind();
                doorLockingRearBlind.rearBlindButton = false;
                doorLockingRearBlind.rearBlindSunProtection = false;
                doorLockingRearBlind.rearBlindReverseGear = true == eventGeneric.getBoolean(0);
                this.dsiCarComfort.setDoorLockingRearBlind(doorLockingRearBlind);
                break;
            }
            case 1073745235: {
                this.dsiCarComfort.setDoorLockingTurnIndRepeat(true == eventGeneric.getBoolean(0));
                break;
            }
        }
    }

    private void toggleAutoLock(boolean bl) {
        if (this.isTraceEnabled()) {
            this.trace().append("toggle autolock. Value: ").append(bl).log();
        }
        this.dsiCarComfort.setDoorLockingAutoLock(bl ? 2 : 0);
    }

    private void toggleComfortOpen(int n) {
        switch (n) {
            case 0: {
                if (ASLCarContainer.getInstance().getNumberOfWindows() == 4) {
                    this.comfortOpenWindowSettings.driverWindow = true;
                    this.comfortOpenWindowSettings.codriverWindow = true;
                    this.comfortOpenWindowSettings.driverRearWindow = true;
                    this.comfortOpenWindowSettings.codriverRearWindow = true;
                } else {
                    this.comfortOpenWindowSettings.driverWindow = true;
                    this.comfortOpenWindowSettings.codriverWindow = true;
                    this.comfortOpenWindowSettings.driverRearWindow = false;
                    this.comfortOpenWindowSettings.codriverRearWindow = false;
                }
                if (!ASLCarContainer.getInstance().getSunRoofAvailable()) break;
                this.comfortOpenWindowSettings.sunRoof = true;
                break;
            }
            case 1: {
                this.comfortOpenWindowSettings.driverWindow = true;
                this.comfortOpenWindowSettings.codriverWindow = false;
                this.comfortOpenWindowSettings.driverRearWindow = false;
                this.comfortOpenWindowSettings.codriverRearWindow = false;
                this.comfortOpenWindowSettings.sunRoof = false;
                break;
            }
            case 2: {
                this.comfortOpenWindowSettings.driverWindow = false;
                this.comfortOpenWindowSettings.codriverWindow = false;
                this.comfortOpenWindowSettings.driverRearWindow = false;
                this.comfortOpenWindowSettings.codriverRearWindow = false;
                this.comfortOpenWindowSettings.sunRoof = false;
                break;
            }
            default: {
                if (!this.isTraceEnabled()) break;
                this.trace().append("[ERROR] Unknown ID for ComfortOpen!").log();
            }
        }
        this.dsiCarComfort.setDoorLockingComfortOpenSettings(this.comfortOpenWindowSettings);
    }

    private void toggleAutoTrunkOpening(boolean bl) {
        if (this.isTraceEnabled()) {
            this.trace().append("toggle auto trunk open. Value: ").append(bl).log();
        }
        this.dsiCarComfort.setDoorLockingBootOpen(bl);
    }

    private void toggleManualUnlock(int n) {
        switch (n) {
            case 0: {
                this.dsiCarComfort.setDoorLockingUnlockingMode(3);
                break;
            }
            case 1: {
                this.dsiCarComfort.setDoorLockingUnlockingMode(1);
                break;
            }
            case 2: {
                this.dsiCarComfort.setDoorLockingUnlockingMode(2);
                break;
            }
            default: {
                if (!this.isTraceEnabled()) break;
                this.trace().append("[INFO] Car.OpenClose: selection  does not exists for manual unlock!").log();
            }
        }
    }

    private void toggleRainClosing(boolean bl) {
        if (this.isTraceEnabled()) {
            this.trace().append("toggle rain closing. value: ").append(bl).log();
        }
        this.dsiCarComfort.setDoorLockingRainClosing(bl);
    }

    private void toggleAutoUnlock(boolean bl) {
        if (this.isTraceEnabled()) {
            this.trace().append("toggle auto unlock. value: ").append(bl).log();
        }
        this.dsiCarComfort.setDoorLockingAutoUnlock(bl);
    }

    private void toggleTheftProtection(boolean bl) {
        if (this.isTraceEnabled()) {
            this.trace().append("toggle theft protection. value: ").append(bl).log();
        }
        this.dsiCarComfort.setDoorLockingConfirmation(bl);
    }

    public void dsiCarComfortUpdateDoorLockingAutoLock(int n, int n2) {
        if (this.isTraceEnabled()) {
            this.trace().append("DSI UPDATE: DoorLockingAutoLock. Values: ").append(n).log();
        }
        this.OPENCLOSE_AUTOLOCK_ACTIVESTATE = n != 0;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10202, (boolean)this.OPENCLOSE_AUTOLOCK_ACTIVESTATE);
    }

    public void dsiCarComfortUpdateDoorLockingUnlockingMode(int n, int n2) {
        if (this.isTraceEnabled()) {
            this.trace().append("DSI UPDATE: DoorLockingSettings. Values: ").append(n).log();
        }
        switch (n) {
            case 1: {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10200, (int)1);
                break;
            }
            case 2: {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10200, (int)2);
                break;
            }
            case 3: {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10200, (int)0);
                break;
            }
            default: {
                if (!this.isTraceEnabled()) break;
                this.trace().append("[INFO] Car.OpenClose: update does not exists for manual unlock!").log();
            }
        }
    }

    public void dsiCarComfortUpdateEasyEntrySteeringColumn(boolean bl, int n) {
        this.isEasyEntryActive = bl;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10587, (boolean)this.isEasyEntryActive);
    }

    public void dsiCarComfortUpdateDoorLockingTheftWarningSettings(DoorLockingTheftWarningSettings doorLockingTheftWarningSettings, int n) {
        this.theftWarningSettings = doorLockingTheftWarningSettings;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10591, (boolean)doorLockingTheftWarningSettings.interior);
    }

    public void dsiCarComfortUpdateDoorLockingComfortOpenSettings(DoorLockingComfortOpenSettings doorLockingComfortOpenSettings, int n) {
        this.comfortOpenWindowSettings = doorLockingComfortOpenSettings;
        this.OPENCLOSE_BOOT_COVER = this.comfortOpenWindowSettings.isRearBlind();
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10206, (boolean)this.OPENCLOSE_BOOT_COVER);
        this.evaluateComfortOpenSettings();
    }

    public void dsiCarComfortUpdateDoorLockingRainClosing(boolean bl, int n) {
        this.OPENCLOSE_RAINPROTECTION_ACTIVESTATE = bl;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10207, (boolean)bl);
    }

    public void dsiCarComfortUpdateDoorLockingWindowAutoClose(boolean bl, int n) {
        this.isWindowAutoClose = bl;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10589, (boolean)this.isWindowAutoClose);
    }

    public void dsiCarComfortUpdateDoorLockingBootOpen(boolean bl, int n) {
        this.OPENCLOSE_AUTOTRUNKOPENING_ACTIVESTATE = bl;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10205, (boolean)bl);
    }

    public void dsiCarComfortUpdateDoorLockingAutoUnlock(boolean bl, int n) {
        this.OPENCLOSE_AUTOUNLOCK_ACTIVESTATE = bl;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10203, (boolean)bl);
    }

    public void dsiCarComfortUpdateDoorLockingConfirmation(boolean bl, int n) {
        this.OPENCLOSE_THEFT_PROTECTION = bl;
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10204, (boolean)bl);
    }

    public void dsiCarComfortUpdateDoorLockingViewOptions(DoorLockingViewOptions doorLockingViewOptions, int n) {
        if (1 == n && 2 == doorLockingViewOptions.rearBlind.state && 0 == doorLockingViewOptions.rearBlind.reason) {
            HsmTargetCarOpenClose.writeBooleanToDatapool((int)10893, (boolean)true);
        } else {
            HsmTargetCarOpenClose.writeBooleanToDatapool((int)10893, (boolean)false);
        }
        if (1 == n && 2 == doorLockingViewOptions.turnIndRepeat.state && 0 == doorLockingViewOptions.turnIndRepeat.reason) {
            HsmTargetCarOpenClose.writeBooleanToDatapool((int)10894, (boolean)true);
        } else {
            HsmTargetCarOpenClose.writeBooleanToDatapool((int)10894, (boolean)false);
        }
    }

    public void dsiCarComfortUpdateDoorLockingTurnIndRepeat(boolean bl, int n) {
        HsmTargetCarOpenClose.writeBooleanToDatapool((int)10890, (boolean)bl);
    }

    public void dsiCarComfortUpdateDoorLockingRearBlind(DoorLockingRearBlind doorLockingRearBlind, int n) {
        if (1 == n && doorLockingRearBlind.rearBlindReverseGear && !doorLockingRearBlind.rearBlindButton && !doorLockingRearBlind.rearBlindSunProtection) {
            HsmTargetCarOpenClose.writeBooleanToDatapool((int)10892, (boolean)true);
        } else {
            HsmTargetCarOpenClose.writeBooleanToDatapool((int)10892, (boolean)false);
        }
    }

    private void evaluateComfortOpenSettings() {
        if (this.isTraceEnabled()) {
            this.trace().append("DSI UPDATE: DoorLockingSettings. Values: ").append(this.comfortOpenWindowSettings.toString()).log();
            this.trace().append("IS SUN ROOF: ").append(ASLCarContainer.getInstance().getSunRoofAvailable()).log();
        }
        if (ASLCarContainer.getInstance().getNumberOfWindows() == 4) {
            if (ASLCarContainer.getInstance().getSunRoofAvailable()) {
                if (this.comfortOpenWindowSettings.isDriverWindow() && this.comfortOpenWindowSettings.isCodriverWindow() && this.comfortOpenWindowSettings.isCodriverRearWindow() && this.comfortOpenWindowSettings.isDriverRearWindow() && this.comfortOpenWindowSettings.isSunRoof()) {
                    HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)0);
                } else if (!(!this.comfortOpenWindowSettings.isDriverWindow() || this.comfortOpenWindowSettings.isCodriverWindow() || this.comfortOpenWindowSettings.isCodriverRearWindow() || this.comfortOpenWindowSettings.isDriverRearWindow() || this.comfortOpenWindowSettings.isSunRoof())) {
                    HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)1);
                } else if (!(this.comfortOpenWindowSettings.isDriverWindow() || this.comfortOpenWindowSettings.isCodriverWindow() || this.comfortOpenWindowSettings.isCodriverRearWindow() || this.comfortOpenWindowSettings.isDriverRearWindow() || this.comfortOpenWindowSettings.isSunRoof())) {
                    HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)2);
                }
            } else if (this.comfortOpenWindowSettings.isDriverWindow() && this.comfortOpenWindowSettings.isCodriverWindow() && this.comfortOpenWindowSettings.isCodriverRearWindow() && this.comfortOpenWindowSettings.isDriverRearWindow()) {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)0);
            } else if (this.comfortOpenWindowSettings.isDriverWindow() && !this.comfortOpenWindowSettings.isCodriverWindow() && !this.comfortOpenWindowSettings.isCodriverRearWindow() && !this.comfortOpenWindowSettings.isDriverRearWindow()) {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)1);
            } else if (!(this.comfortOpenWindowSettings.isDriverWindow() || this.comfortOpenWindowSettings.isCodriverWindow() || this.comfortOpenWindowSettings.isCodriverRearWindow() || this.comfortOpenWindowSettings.isDriverRearWindow())) {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)2);
            }
        } else if (ASLCarContainer.getInstance().getSunRoofAvailable()) {
            if (this.comfortOpenWindowSettings.isDriverWindow() && this.comfortOpenWindowSettings.isCodriverWindow() && this.comfortOpenWindowSettings.isSunRoof()) {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)0);
            } else if (this.comfortOpenWindowSettings.isDriverWindow() && !this.comfortOpenWindowSettings.isCodriverWindow() && !this.comfortOpenWindowSettings.isSunRoof()) {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)1);
            } else if (!(this.comfortOpenWindowSettings.isDriverWindow() || this.comfortOpenWindowSettings.isCodriverWindow() || this.comfortOpenWindowSettings.isSunRoof())) {
                HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)2);
            }
        } else if (this.comfortOpenWindowSettings.driverWindow && this.comfortOpenWindowSettings.codriverWindow) {
            HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)0);
        } else if (this.comfortOpenWindowSettings.driverWindow && !this.comfortOpenWindowSettings.codriverWindow) {
            HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)1);
        } else if (!this.comfortOpenWindowSettings.driverWindow && !this.comfortOpenWindowSettings.codriverWindow) {
            HsmTargetCarOpenClose.writeIntegerToDatapool((int)10199, (int)2);
        }
    }

    private void initDefaultValues() {
        this.OPENCLOSE_AUTOLOCK_ACTIVESTATE = false;
        this.OPENCLOSE_RAINPROTECTION_ACTIVESTATE = false;
        this.OPENCLOSE_AUTOTRUNKOPENING_ACTIVESTATE = false;
        this.OPENCLOSE_AUTOUNLOCK_ACTIVESTATE = false;
        this.OPENCLOSE_THEFT_PROTECTION = false;
        this.OPENCLOSE_BOOT_COVER = false;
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
