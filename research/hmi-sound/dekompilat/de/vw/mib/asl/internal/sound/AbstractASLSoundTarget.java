/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.internal.framework.AbstractASLTarget
 *  de.vw.mib.genericevents.GenericEvents
 */
package de.vw.mib.asl.internal.sound;

import de.vw.mib.asl.framework.internal.framework.AbstractASLTarget;
import de.vw.mib.genericevents.GenericEvents;

public abstract class AbstractASLSoundTarget
extends AbstractASLTarget {
    public AbstractASLSoundTarget(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
    }

    public int getSubClassifier() {
        return 16;
    }
}
