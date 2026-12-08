/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence2.AbstractPersistenceDataHandler
 *  de.vw.mib.asl.framework.api.persistence2.Persistable
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceModule
 *  de.vw.mib.log4mib.Logger
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.persistence2.AbstractPersistenceDataHandler;
import de.vw.mib.asl.framework.api.persistence2.Persistable;
import de.vw.mib.asl.framework.api.persistence2.PersistenceModule;
import de.vw.mib.asl.sound.persistence.SoundSettings;
import de.vw.mib.log4mib.Logger;
import java.util.Map;

class SoundSettingsHandler
extends AbstractPersistenceDataHandler {
    private final SoundSettings handledPersistable;
    private final PersistenceModule module;
    static final boolean $assertionsDisabled = !(class$de$vw$mib$asl$sound$persistence$SoundSettingsHandler == null ? (class$de$vw$mib$asl$sound$persistence$SoundSettingsHandler = SoundSettingsHandler.class$("de.vw.mib.asl.sound.persistence.SoundSettingsHandler")) : class$de$vw$mib$asl$sound$persistence$SoundSettingsHandler).desiredAssertionStatus();
    static Class class$de$vw$mib$asl$sound$persistence$SoundSettingsHandler;

    SoundSettingsHandler(SoundSettings soundSettings, Logger logger, PersistenceModule persistenceModule) {
        super(logger);
        if (!$assertionsDisabled && soundSettings == null) {
            throw new AssertionError();
        }
        this.handledPersistable = soundSettings;
        this.module = persistenceModule;
    }

    public void handle(int n, boolean bl) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "boolean");
    }

    public void handle(int n, char c) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "char");
    }

    public void handle(int n, byte by) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "byte");
    }

    public void handle(int n, short s) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "short");
    }

    public void handle(int n, int n2) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "int");
    }

    public void handle(int n, long l) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "long");
    }

    public void handle(int n, float f) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "float");
    }

    public void handle(int n, double d) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "double");
    }

    public void handle(int n, String string) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "String");
    }

    public void handle(int n, Persistable persistable) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "Persistable");
    }

    public void handle(int n, Map.Entry entry) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "Map");
    }

    public void handleEmptyCollection(int n) {
        switch (n) {
            default: 
        }
        this.logUnknownField(n, "Container");
    }

    protected int[] getFieldIds() {
        return new int[0];
    }

    protected void installDefaultValue(int n) {
        switch (n) {
            default: 
        }
        this.getLogger().warn(32).append("Cannot install default value: Unknown field ID (").append(n).append(")").log();
    }

    protected boolean validate() {
        return true;
    }

    protected int getPersistableId() {
        return 1;
    }

    protected boolean performValidation() {
        return true;
    }

    protected boolean invokeExternalMethods() {
        return true;
    }

    void preventUnusedModuleWarning__doNotInvoke() {
        this.module.getVersion();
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
