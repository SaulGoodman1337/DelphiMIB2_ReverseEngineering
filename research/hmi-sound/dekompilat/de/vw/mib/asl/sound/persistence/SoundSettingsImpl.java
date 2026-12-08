/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory
 *  de.vw.mib.asl.framework.api.persistence.ASLPersistenceFactory
 *  de.vw.mib.asl.framework.api.persistence2.AbstractPersistable
 *  de.vw.mib.asl.framework.api.persistence2.HandlerFactory
 *  de.vw.mib.asl.framework.api.persistence2.Persistable
 *  de.vw.mib.asl.framework.api.persistence2.PersistenceModule
 */
package de.vw.mib.asl.sound.persistence;

import de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory;
import de.vw.mib.asl.framework.api.persistence.ASLPersistenceFactory;
import de.vw.mib.asl.framework.api.persistence2.AbstractPersistable;
import de.vw.mib.asl.framework.api.persistence2.HandlerFactory;
import de.vw.mib.asl.framework.api.persistence2.Persistable;
import de.vw.mib.asl.framework.api.persistence2.PersistenceModule;
import de.vw.mib.asl.sound.persistence.SoundSettings;

class SoundSettingsImpl
extends AbstractPersistable
implements SoundSettings {
    private final PersistenceModule module;
    private int eqMode;
    private short eqUserTreble;
    private short eqUserMiddle;
    private short eqUserBass;
    private int eqPresetCanton;
    private boolean userMuteActive;

    SoundSettingsImpl(PersistenceModule persistenceModule) {
        super(ASLFrameworkFactory.getASLFrameworkAPI().getASLLogger(), ASLPersistenceFactory.getPersistenceApi());
        this.module = persistenceModule;
    }

    public int getId() {
        return 1;
    }

    public boolean hasUserSpecificData() {
        return true;
    }

    public void updateRootPersistable(Persistable persistable) {
        this.setRootPersistable(persistable);
    }

    public int getEqMode() {
        return this.eqMode;
    }

    public void setEqMode(int n) {
        this.eqMode = n;
        this.markDirty();
    }

    public short getEqUserTreble() {
        return this.eqUserTreble;
    }

    public void setEqUserTreble(short s) {
        this.eqUserTreble = s;
        this.markDirty();
    }

    public short getEqUserMiddle() {
        return this.eqUserMiddle;
    }

    public void setEqUserMiddle(short s) {
        this.eqUserMiddle = s;
        this.markDirty();
    }

    public short getEqUserBass() {
        return this.eqUserBass;
    }

    public void setEqUserBass(short s) {
        this.eqUserBass = s;
        this.markDirty();
    }

    public int getEqPresetCanton() {
        return this.eqPresetCanton;
    }

    public void setEqPresetCanton(int n) {
        this.eqPresetCanton = n;
        this.markDirty();
    }

    public boolean isUserMuteActive() {
        return this.userMuteActive;
    }

    public void setUserMuteActive(boolean bl) {
        this.userMuteActive = bl;
        this.markDirty();
    }

    public void resetToDefaults() {
        HandlerFactory handlerFactory = this.module.getHandlerFactory();
        handlerFactory.createCommonHandler((Persistable)this).finish();
        handlerFactory.createUserHandler((Persistable)this).finish();
    }
}
