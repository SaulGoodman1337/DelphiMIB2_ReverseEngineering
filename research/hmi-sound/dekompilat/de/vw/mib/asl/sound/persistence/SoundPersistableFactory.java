/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence2.HandlerFactory
 *  de.vw.mib.asl.framework.api.persistence2.Persistable
 *  de.vw.mib.asl.framework.api.persistence2.PersistableFactory
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceException
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceModule
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.persistence2.HandlerFactory;
import de.vw.mib.asl.framework.api.persistence2.Persistable;
import de.vw.mib.asl.framework.api.persistence2.PersistableFactory;
import de.vw.mib.asl.framework.api.persistence2.PersistenceException;
import de.vw.mib.asl.framework.api.persistence2.PersistenceModule;
import de.vw.mib.asl.sound.persistence.SoundSettingsImpl;

class SoundPersistableFactory
implements PersistableFactory {
    private final PersistenceModule module;
    static final boolean $assertionsDisabled = !(class$de$vw$mib$asl$sound$persistence$SoundPersistableFactory == null ? (class$de$vw$mib$asl$sound$persistence$SoundPersistableFactory = SoundPersistableFactory.class$("de.vw.mib.asl.sound.persistence.SoundPersistableFactory")) : class$de$vw$mib$asl$sound$persistence$SoundPersistableFactory).desiredAssertionStatus();
    static Class class$de$vw$mib$asl$sound$persistence$SoundPersistableFactory;

    SoundPersistableFactory(PersistenceModule persistenceModule) {
        if (!$assertionsDisabled && persistenceModule == null) {
            throw new AssertionError();
        }
        this.module = persistenceModule;
    }

    public Persistable createPersistable(int n) throws PersistenceException {
        switch (n) {
            case 1: {
                return new SoundSettingsImpl(this.module);
            }
        }
        throw new PersistenceException("The persistable ID '" + n + "' is unknown in the module Sound");
    }

    public Persistable createPersistableWithDefaults(int n) throws PersistenceException {
        HandlerFactory handlerFactory = this.module.getHandlerFactory();
        switch (n) {
            case 1: {
                SoundSettingsImpl soundSettingsImpl = new SoundSettingsImpl(this.module);
                handlerFactory.createCommonHandler((Persistable)soundSettingsImpl).finish();
                handlerFactory.createUserHandler((Persistable)soundSettingsImpl).finish();
                return soundSettingsImpl;
            }
        }
        throw new PersistenceException("The persistable ID '" + n + "' is unknown in the module Sound");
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
