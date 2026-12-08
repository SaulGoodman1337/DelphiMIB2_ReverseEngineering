/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence2.HandlerFactory
 *  de.vw.mib.asl.framework.api.persistence2.PersistableFactory
 *  de.vw.mib.asl.framework.api.persistence2.PersistableSerializerFactory
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceModule
 *  de.vw.mib.log4mib.Logger
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.persistence2.HandlerFactory;
import de.vw.mib.asl.framework.api.persistence2.PersistableFactory;
import de.vw.mib.asl.framework.api.persistence2.PersistableSerializerFactory;
import de.vw.mib.asl.framework.api.persistence2.PersistenceModule;
import de.vw.mib.asl.sound.persistence.SoundHandlerFactory;
import de.vw.mib.asl.sound.persistence.SoundPersistableFactory;
import de.vw.mib.asl.sound.persistence.SoundSerializerFactory;
import de.vw.mib.log4mib.Logger;

class SoundPersistenceModule
implements PersistenceModule {
    private final HandlerFactory handlerFactory;
    private final PersistableFactory persistableFactory;
    private final PersistableSerializerFactory serializerFactory;

    SoundPersistenceModule(Logger logger) {
        this.handlerFactory = new SoundHandlerFactory(logger, this);
        this.persistableFactory = new SoundPersistableFactory(this);
        this.serializerFactory = new SoundSerializerFactory();
    }

    public String getName() {
        return "Sound";
    }

    public long getVersion() {
        return 0L;
    }

    public HandlerFactory getHandlerFactory() {
        return this.handlerFactory;
    }

    public PersistableFactory getPersistableFactory() {
        return this.persistableFactory;
    }

    public PersistableSerializerFactory getSerializerFactory() {
        return this.serializerFactory;
    }

    public boolean isUserSpecific() {
        return true;
    }

    public byte[] getDeclaration() {
        return new byte[]{0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 1, 6, 4, 0, 0, 0, 1, 3, 0, 0, 0, 2, 3, 0, 0, 0, 3, 3, 0, 0, 0, 4, 4, 0, 0, 0, 5, 0, 0, 0, 0, 6};
    }
}
