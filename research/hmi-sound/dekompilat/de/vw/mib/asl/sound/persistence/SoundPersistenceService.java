/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence2.ModulePersistenceService
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.persistence2.ModulePersistenceService;
import de.vw.mib.asl.sound.persistence.SoundSettings;

public interface SoundPersistenceService
extends ModulePersistenceService {
    public SoundSettings loadSoundSettings();

    public SoundSettings createSoundSettings();
}
