/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence2.HandlerFactory
 *  de.vw.mib.asl.framework.api.persistence2.Persistable
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceDataHandler
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceModule
 *  de.vw.mib.log4mib.Logger
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.persistence2.HandlerFactory;
import de.vw.mib.asl.framework.api.persistence2.Persistable;
import de.vw.mib.asl.framework.api.persistence2.PersistenceDataHandler;
import de.vw.mib.asl.framework.api.persistence2.PersistenceModule;
import de.vw.mib.asl.sound.persistence.SoundSettings;
import de.vw.mib.asl.sound.persistence.SoundSettingsHandler;
import de.vw.mib.asl.sound.persistence.SoundSettingsUserHandler;
import de.vw.mib.log4mib.Logger;

class SoundHandlerFactory
implements HandlerFactory {
    private final Logger logger;
    private final PersistenceModule module;
    static final boolean $assertionsDisabled = !(class$de$vw$mib$asl$sound$persistence$SoundHandlerFactory == null ? (class$de$vw$mib$asl$sound$persistence$SoundHandlerFactory = SoundHandlerFactory.class$("de.vw.mib.asl.sound.persistence.SoundHandlerFactory")) : class$de$vw$mib$asl$sound$persistence$SoundHandlerFactory).desiredAssertionStatus();
    static Class class$de$vw$mib$asl$sound$persistence$SoundHandlerFactory;

    SoundHandlerFactory(Logger logger, PersistenceModule persistenceModule) {
        if (!$assertionsDisabled && logger == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && persistenceModule == null) {
            throw new AssertionError();
        }
        this.logger = logger;
        this.module = persistenceModule;
    }

    public PersistenceDataHandler createCommonHandler(Persistable persistable) throws IllegalArgumentException {
        if (persistable == null) {
            throw new IllegalArgumentException("Cannot create PersistenceDataHandler for null persistable.");
        }
        switch (persistable.getId()) {
            case 1: {
                return new SoundSettingsHandler((SoundSettings)persistable, this.logger, this.module);
            }
        }
        throw new IllegalArgumentException("The persistable with id '" + persistable.getId() + "' is unknown for the persistence module 'Sound'");
    }

    public PersistenceDataHandler createUserHandler(Persistable persistable) throws IllegalArgumentException {
        if (persistable == null) {
            throw new IllegalArgumentException("Cannot create PersistenceDataHandler for null persistable.");
        }
        switch (persistable.getId()) {
            case 1: {
                return new SoundSettingsUserHandler((SoundSettings)persistable, this.logger, this.module);
            }
        }
        throw new IllegalArgumentException("The persistable with id '" + persistable.getId() + "' is unknown for the persistence module 'Sound'");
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
