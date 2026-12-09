/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.internal.framework.AbstractASLTarget
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.Target
 *  org.dsi.ifc.carcomfort.DSICarComfort
 */
package de.vw.mib.asl.internal.car.comfort;

import de.vw.mib.asl.framework.internal.framework.AbstractASLTarget;
import de.vw.mib.asl.internal.car.ASLCarContainer;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.Target;
import org.dsi.ifc.carcomfort.DSICarComfort;

public class HsmTargetCarWipers
extends AbstractASLTarget {
    private DSICarComfort dsiCarComfort;
    private boolean RAINSENSOR_ACTIVESTATE;
    private boolean REARWIPING_ACTIVESTATE;
    static Class class$org$dsi$ifc$carcomfort$DSICarComfort;
    static Class class$org$dsi$ifc$carcomfort$DSICarComfortListener;

    public HsmTargetCarWipers(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
    }

    public int getSubClassifier() {
        return 0x1000000;
    }

    public int getDefaultTargetId() {
        return 1200015;
    }

    private void registerModelEvents() {
        this.addObservers(new int[]{1073744928, 1073744929});
    }

    private void registerOnCarComfort() {
        this.dsiCarComfort = (DSICarComfort)ASLCarContainer.getInstance().getDSIProxy().getService((Target)this, class$org$dsi$ifc$carcomfort$DSICarComfort == null ? (class$org$dsi$ifc$carcomfort$DSICarComfort = HsmTargetCarWipers.class$("org.dsi.ifc.carcomfort.DSICarComfort")) : class$org$dsi$ifc$carcomfort$DSICarComfort);
        this.dsiCarComfort.setNotification(new int[]{23, 25, 27}, ASLCarContainer.getInstance().getAdapterFactory().createDSIListenerMethodAdapter((Target)this, class$org$dsi$ifc$carcomfort$DSICarComfortListener == null ? (class$org$dsi$ifc$carcomfort$DSICarComfortListener = HsmTargetCarWipers.class$("org.dsi.ifc.carcomfort.DSICarComfortListener")) : class$org$dsi$ifc$carcomfort$DSICarComfortListener));
    }

    public void gotEvent(EventGeneric eventGeneric) throws Exception {
        switch (eventGeneric.getReceiverEventId()) {
            case 106: {
                this.registerModelEvents();
                this.registerOnCarComfort();
                this.RAINSENSOR_ACTIVESTATE = false;
                this.REARWIPING_ACTIVESTATE = false;
                break;
            }
            case 1073744928: {
                this.dsiCarComfort.setWiperRainSensorOnOff(!this.RAINSENSOR_ACTIVESTATE);
                break;
            }
            case 1073744929: {
                this.dsiCarComfort.setWiperRearWiping(!this.REARWIPING_ACTIVESTATE);
                break;
            }
        }
    }

    public void dsiCarComfortUpdateWiperRainSensorOnOff(boolean bl, int n) {
        if (this.isTraceEnabled()) {
            this.trace().append("DSI UPDATE: rain sensor. value: ").append(bl).log();
        }
        HsmTargetCarWipers.writeBooleanToDatapool((int)10211, (boolean)bl);
        this.RAINSENSOR_ACTIVESTATE = bl;
    }

    public void dsiCarComfortUpdateWiperRearWiping(boolean bl, int n) {
        if (this.isTraceEnabled()) {
            this.trace().append("DSI UPDATE: rear wiping. value: ").append(bl).log();
        }
        HsmTargetCarWipers.writeBooleanToDatapool((int)10212, (boolean)bl);
        this.REARWIPING_ACTIVESTATE = bl;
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
