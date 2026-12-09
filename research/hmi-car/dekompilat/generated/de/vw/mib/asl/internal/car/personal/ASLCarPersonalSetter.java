/*
 * Decompiled with CFR 0.152.
 */
package generated.de.vw.mib.asl.internal.car.personal;

public interface ASLCarPersonalSetter {
    public static final int TOGGLE_MDM_SYSTEM_ACTIVE = 0x40000CCC;
    public static final int RESET_ALL = 1073745101;
    public static final int RESET_DRIVER = 1073745102;
    public static final int RESET_DRIVER__P0_ID__INT = 0;
    public static final int COPY_DRIVER = 1073745103;
    public static final int COPY_DRIVER__P0_SOURCE_ID__INT = 0;
    public static final int COPY_DRIVER__P1_DESTINATION_ID__INT = 1;
    public static final int SET_EDIT_DRIVER_ID = 1073745104;
    public static final int SET_EDIT_DRIVER_ID__P0_ID__INT = 0;
    public static final int SET_ACTIVE_DRIVER = 1073745105;
    public static final int SET_ACTIVE_DRIVER__P0_ID__INT = 0;
    public static final int SET_ASSIGN_KEY_MODE = 1073745129;
    public static final int SET_ASSIGN_KEY_MODE__P0_MODE__INT = 0;
    public static final int SET_ASSIGN_KEY_MODE__MODE__C0_AUTOMATICALLY = 0;
    public static final int SET_ASSIGN_KEY_MODE__MODE__C1_MANUALLY = 1;
    public static final int ASSIGN_KEY_NOW = 1073745130;
    public static final int ABORT_CHANGE_PHYSICAL_SETTINGS = 1073745131;
    public static final int ASSIGN_KEY_TEMP = 1073745158;
    public static final int ASSIGN_KEY_TEMP__P0_FUNCTION__BOOLEAN = 0;
    public static final boolean ASSIGN_KEY_TEMP__FUNCTION__C0_FALSE = false;
    public static final boolean ASSIGN_KEY_TEMP__FUNCTION__C1_TRUE = true;
}
