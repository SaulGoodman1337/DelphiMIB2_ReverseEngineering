/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence2.PersistableSerializer
 *  de.vw.mib.asl.framework.api.persistence2.PersistableSerializerFactory
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceException
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.persistence2.PersistableSerializer;
import de.vw.mib.asl.framework.api.persistence2.PersistableSerializerFactory;
import de.vw.mib.asl.framework.api.persistence2.PersistenceException;
import de.vw.mib.asl.sound.persistence.SoundSettingsSerializer;

class SoundSerializerFactory
implements PersistableSerializerFactory {
    SoundSerializerFactory() {
    }

    public PersistableSerializer createSerializer(int n) throws PersistenceException {
        switch (n) {
            case 1: {
                return new SoundSettingsSerializer(this);
            }
        }
        throw new PersistenceException("The persistable ID 'persistableId' is unknown in the module Sound");
    }
}
