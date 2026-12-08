/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence2.Persistable
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.persistence2.Persistable;

public interface SoundSettings
extends Persistable {
    public int getEqMode();

    public void setEqMode(int var1);

    public short getEqUserTreble();

    public void setEqUserTreble(short var1);

    public short getEqUserMiddle();

    public void setEqUserMiddle(short var1);

    public short getEqUserBass();

    public void setEqUserBass(short var1);

    public int getEqPresetCanton();

    public void setEqPresetCanton(int var1);

    public boolean isUserMuteActive();

    public void setUserMuteActive(boolean var1);
}
