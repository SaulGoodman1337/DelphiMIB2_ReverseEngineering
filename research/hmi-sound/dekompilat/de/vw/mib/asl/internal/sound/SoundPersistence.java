/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.persistence.ASLPersistenceFactory
 *  de.vw.mib.asl.framework.api.persistence.AbstractSharedPersistable
 *  de.vw.mib.asl.framework.api.persistence.Persistable
 *  de.vw.mib.asl.framework.api.persistence.PersistenceInputStream
 *  de.vw.mib.asl.framework.api.persistence.PersistenceOutputStream
 *  de.vw.mib.asl.framework.api.persistence.SharedPersistable
 *  de.vw.mib.asl.framework.api.persistence2.GlobalProfileChangeListener
 *  de.vw.mib.asl.framework.api.persistence2.dsi.DsiAwareProfileChangeListener
 *  de.vw.mib.asl.framework.api.persistence2.dsi.DsiAwareProfileChangeListenerCallback
 *  de.vw.mib.asl.framework.internal.framework.ServiceManager
 *  de.vw.mib.genericevents.EventGeneric
 */
package de.vw.mib.asl.internal.sound;

import de.vw.mib.asl.framework.api.persistence.ASLPersistenceFactory;
import de.vw.mib.asl.framework.api.persistence.AbstractSharedPersistable;
import de.vw.mib.asl.framework.api.persistence.Persistable;
import de.vw.mib.asl.framework.api.persistence.PersistenceInputStream;
import de.vw.mib.asl.framework.api.persistence.PersistenceOutputStream;
import de.vw.mib.asl.framework.api.persistence.SharedPersistable;
import de.vw.mib.asl.framework.api.persistence2.GlobalProfileChangeListener;
import de.vw.mib.asl.framework.api.persistence2.dsi.DsiAwareProfileChangeListener;
import de.vw.mib.asl.framework.api.persistence2.dsi.DsiAwareProfileChangeListenerCallback;
import de.vw.mib.asl.framework.internal.framework.ServiceManager;
import de.vw.mib.asl.internal.sound.ASLSoundData;
import de.vw.mib.asl.sound.persistence.SoundPersistenceService;
import de.vw.mib.asl.sound.persistence.SoundPersistenceServiceImpl;
import de.vw.mib.asl.sound.persistence.SoundSettings;
import de.vw.mib.genericevents.EventGeneric;
import java.io.IOException;

public final class SoundPersistence
extends AbstractSharedPersistable {
    private static SoundPersistence instance;
    private static final short VERSION = 3;
    private static final short[] SUPPORTED_VERSIONS;
    private static final int EQ_MODE_DEFAULT = 1;
    private static final short EQ_USER_TREBLE_DEFAULT = 0;
    private static final short EQ_USER_MIDDLE_DEFAULT = 0;
    private static final short EQ_USER_BASS_DEFAULT = 0;
    private static final int EQ_PRESET_CANTON_DEFAULT = 0;
    private static final boolean USER_MUTE_ACTIVE_DEFAULT = false;
    private int eqMode = 1;
    private short eqUserTreble = 0;
    private short eqUserMiddle = 0;
    private short eqUserBass = 0;
    private int eqPresetCanton = 0;
    private boolean userMuteActive = false;
    public final SoundPersistenceService soundPersistenceService = SoundPersistenceServiceImpl.getInstance();
    private SoundSettings persistence;
    private boolean profileChangeOngoing = false;
    protected boolean mutepersonalizationTriggeredByMe = false;
    protected boolean profileChanceWithAudioMuteClampOngoing = false;

    public static int getEqModeDefault() {
        return 1;
    }

    public static int getEqPresetCantonDefault() {
        return 0;
    }

    public SoundPersistence() {
        super(5026, 100L);
        this.clear();
        this.loadPersistence2_0();
    }

    void loadPersistence2_0() {
        this.persistence = this.soundPersistenceService.loadSoundSettings();
    }

    public static SoundPersistence getInstance() {
        if (instance == null) {
            instance = new SoundPersistence();
            ServiceManager.persistence.registerSharedPersistable((SharedPersistable)instance);
            ServiceManager.persistence.loadPersistable(instance.getNamespace(), instance.getKey(), (Persistable)instance);
            instance.registerProfileChangeHandler();
        }
        return instance;
    }

    public void registerProfileChangeHandler() {
        DsiAwareProfileChangeListener dsiAwareProfileChangeListener = new DsiAwareProfileChangeListener(this){
            private final SoundPersistence this$0;
            {
                this.this$0 = soundPersistence;
            }

            public void prepareForProfileChange(DsiAwareProfileChangeListenerCallback dsiAwareProfileChangeListenerCallback) {
                dsiAwareProfileChangeListenerCallback.notifyTaskDone(true);
            }

            public void changeProfilePreDsi(DsiAwareProfileChangeListenerCallback dsiAwareProfileChangeListenerCallback) {
                ASLSoundData.initSoundSettings();
                if (!this.this$0.profileChanceWithAudioMuteClampOngoing) {
                    ServiceManager.logger.info(16).append("SoundP detected MUTE_PERSONALIZATION not active. Save the world.").log();
                    EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000002);
                    eventGeneric.setInt(0, 206);
                    ServiceManager.eventMain.getEventDispatcher().sendSafe(eventGeneric);
                    this.this$0.mutepersonalizationTriggeredByMe = true;
                }
                dsiAwareProfileChangeListenerCallback.notifyTaskDone(true);
            }

            public void changeProfilePostDsi(DsiAwareProfileChangeListenerCallback dsiAwareProfileChangeListenerCallback) {
                this.this$0.loadPersistence2_0();
                EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(1390002, 1390002, 100004);
                ServiceManager.eventMain.getEventDispatcher().sendSafe(eventGeneric);
                if (this.this$0.mutepersonalizationTriggeredByMe) {
                    ServiceManager.logger.info(16).append("SoundP release my MUTE_PERSONALIZATION").log();
                    EventGeneric eventGeneric2 = ServiceManager.mGenericEventFactory.newEvent(4000004);
                    eventGeneric2.setInt(0, 206);
                    ServiceManager.eventMain.getEventDispatcher().sendSafe(eventGeneric2);
                    this.this$0.mutepersonalizationTriggeredByMe = false;
                }
                dsiAwareProfileChangeListenerCallback.notifyTaskDone(true);
            }
        };
        this.soundPersistenceService.addProfileChangeListener(dsiAwareProfileChangeListener);
        ASLPersistenceFactory.getPersistenceApi().getPersistenceSyncApi().addGlobalProfileChangeListener(new GlobalProfileChangeListener(this){
            private final SoundPersistence this$0;
            {
                this.this$0 = soundPersistence;
            }

            public void onProfileChangeStarted() {
                if (ServiceManager.logger.isTraceEnabled(16)) {
                    ServiceManager.logger.trace(16).append("SoundP Received ProfileChangeStarted COMMON").log();
                }
                this.this$0.setProfileChangeOngoing(true);
            }

            public void onProfileChangeCompleted() {
                if (ServiceManager.logger.isTraceEnabled(16)) {
                    ServiceManager.logger.trace(16).append("SoundP Received ProfileChangeCompleted COMMON").log();
                }
                this.this$0.setProfileChangeOngoing(false);
                EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(1390002, 1390002, 100005);
                ServiceManager.eventMain.getEventDispatcher().sendSafe(eventGeneric);
            }
        }, 0);
        ASLPersistenceFactory.getPersistenceApi().getPersistenceSyncApi().addGlobalProfileChangeListener(new GlobalProfileChangeListener(this){
            private final SoundPersistence this$0;
            {
                this.this$0 = soundPersistence;
            }

            public void onProfileChangeStarted() {
                if (ServiceManager.logger.isTraceEnabled(16)) {
                    ServiceManager.logger.trace(16).append("SoundP Received ProfileChangeStarted AUDIO").log();
                }
                this.this$0.profileChanceWithAudioMuteClampOngoing = true;
            }

            public void onProfileChangeCompleted() {
                if (ServiceManager.logger.isTraceEnabled(16)) {
                    ServiceManager.logger.trace(16).append("SoundP Received ProfileChangeCompleted AUDIO").log();
                }
                this.this$0.profileChanceWithAudioMuteClampOngoing = false;
            }
        }, 10);
    }

    public void resetValues() {
        this.clear();
        this.markDirty(true);
    }

    public void resetToDefaults() {
        this.clear();
    }

    public void clear() {
        if (ServiceManager.logger.isTraceEnabled(16)) {
            ServiceManager.logger.trace(16).append("SoundPersistence.clear()").log();
        }
        if (this.persistence != null) {
            this.persistence.resetToDefaults();
        } else {
            this.persistence = this.soundPersistenceService.createSoundSettings();
        }
        this.eqMode = 1;
        this.eqUserTreble = 0;
        this.eqUserMiddle = 0;
        this.eqUserBass = 0;
        this.eqPresetCanton = 0;
        this.userMuteActive = false;
    }

    public void fromStreamInternal(PersistenceInputStream persistenceInputStream, short s) throws IOException {
        if (ServiceManager.logger.isTraceEnabled(16)) {
            ServiceManager.logger.trace(16).append("SoundPersistence.fromStreamInternal()").log();
        }
        this.eqMode = persistenceInputStream.readInt();
        this.eqUserTreble = persistenceInputStream.readShort();
        this.eqUserMiddle = persistenceInputStream.readShort();
        this.eqUserBass = persistenceInputStream.readShort();
        this.eqPresetCanton = persistenceInputStream.readInt();
        this.userMuteActive = persistenceInputStream.readBoolean();
    }

    public void toStreamInternal(PersistenceOutputStream persistenceOutputStream) throws IOException {
        if (ServiceManager.logger.isTraceEnabled(16)) {
            ServiceManager.logger.trace(16).append("SoundPersistence.toStreamInternal()").log();
        }
        persistenceOutputStream.writeInt(this.eqMode);
        persistenceOutputStream.writeShort((int)this.eqUserTreble);
        persistenceOutputStream.writeShort((int)this.eqUserMiddle);
        persistenceOutputStream.writeShort((int)this.eqUserBass);
        persistenceOutputStream.writeInt(this.eqPresetCanton);
        persistenceOutputStream.writeBoolean(this.userMuteActive);
    }

    public void clearUnknownValues(short s) {
    }

    public short[] getSupportedVersions() {
        return SUPPORTED_VERSIONS;
    }

    public short getVersion() {
        return 3;
    }

    public int getEqMode() {
        return this.persistence.getEqMode();
    }

    public void setEqMode(int n) {
        this.persistence.setEqMode(n);
    }

    public short getEqUserTreble() {
        return this.persistence.getEqUserTreble();
    }

    public void setEqUserTreble(short s) {
        this.persistence.setEqUserTreble(s);
    }

    public short getEqUserMiddle() {
        return this.persistence.getEqUserMiddle();
    }

    public void setEqUserMiddle(short s) {
        this.persistence.setEqUserMiddle(s);
    }

    public short getEqUserBass() {
        return this.persistence.getEqUserBass();
    }

    public void setEqUserBass(short s) {
        this.persistence.setEqUserBass(s);
    }

    public int getEqPresetCanton() {
        return this.persistence.getEqPresetCanton();
    }

    public void setEqPresetCanton(int n) {
        this.persistence.setEqPresetCanton(n);
    }

    public boolean getUserMuteActive() {
        return this.persistence.isUserMuteActive();
    }

    public void setUserMuteActive(boolean bl) {
        this.persistence.setUserMuteActive(bl);
    }

    public boolean isProfileChangeOngoing() {
        return this.profileChangeOngoing;
    }

    public void setProfileChangeOngoing(boolean bl) {
        this.profileChangeOngoing = bl;
    }

    static {
        SUPPORTED_VERSIONS = NO_SUPPORTED_VERSION;
    }
}
