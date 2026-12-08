/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.api.system.ASLSystemFactory
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory
 *  de.vw.mib.asl.framework.api.persistence2.AbstractProfileChangeHandler
 *  de.vw.mib.asl.framework.api.persistence2.ProfileChangeListener
 *  de.vw.mib.asl.framework.internal.framework.AbstractASLHsmTarget
 *  de.vw.mib.asl.framework.internal.framework.ServiceManager
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEventException
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.Target
 *  de.vw.mib.genericevents.hsm.AbstractHsmState
 *  de.vw.mib.genericevents.hsm.Hsm
 *  de.vw.mib.genericevents.hsm.HsmState
 *  de.vw.mib.sound.asl.ASLSoundWaveplayer
 *  org.dsi.ifc.base.DSIListener
 *  org.dsi.ifc.waveplayer.DSIWavePlayer
 *  org.dsi.ifc.waveplayer.DSIWavePlayerListener
 */
package de.vw.mib.asl.internal.sound;

import de.vw.mib.asl.api.system.ASLSystemFactory;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory;
import de.vw.mib.asl.framework.api.persistence2.AbstractProfileChangeHandler;
import de.vw.mib.asl.framework.api.persistence2.ProfileChangeListener;
import de.vw.mib.asl.framework.internal.framework.AbstractASLHsmTarget;
import de.vw.mib.asl.framework.internal.framework.ServiceManager;
import de.vw.mib.asl.internal.sound.AbstractASLHsmSoundTarget;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEventException;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.Target;
import de.vw.mib.genericevents.hsm.AbstractHsmState;
import de.vw.mib.genericevents.hsm.Hsm;
import de.vw.mib.genericevents.hsm.HsmState;
import de.vw.mib.sound.asl.ASLSoundWaveplayer;
import org.dsi.ifc.audio.DSIAudioManagement;
import org.dsi.ifc.audio.DSIAudioManagementListener;
import org.dsi.ifc.base.DSIListener;
import org.dsi.ifc.waveplayer.DSIWavePlayer;
import org.dsi.ifc.waveplayer.DSIWavePlayerListener;

public class HsmSoundWaveplayerHandling
extends AbstractASLHsmSoundTarget
implements ASLSoundWaveplayer {
    protected DSIWavePlayer dsiWavePlayer;
    protected DSIWavePlayerListener dsiWavePlayerListener;
    protected DSIAudioManagement dsiAudioManagement;
    protected DSIAudioManagementListener dsiAudioManagementListener;
    final HsmState stateInit;
    final HsmState stateWaveplayerMain;
    final HsmState stateWaveplayerIdle;
    final HsmState stateWaveplayerTriggering;
    final HsmState stateWaveplayerTriggeringTrigger;
    final HsmState stateWaveplayerTriggeringTriggerDefaultTone;
    final HsmState stateWaveplayerActive;
    final HsmState stateWaveplayerAborting;
    final HsmState stateWaveplayerConnecting;
    final HsmState stateWaveplayerTonesetting;
    final HsmState stateWaveplayerFading;
    final HsmState stateWaveplayerDisconnecting;
    static int actPlayTone = -1;
    static int newPlayTone = -1;
    public EventGeneric pendingSystemBeep;
    protected final int EV_RESPONSE_TONE_NAVPOI_CONNECTION_SET;
    protected final int EV_RESPONSE_TONE_NAVPOI_FADEDIN;
    protected final int EV_RESPONSE_TONE_NAVPOI_CONNECTION_RELEASED;
    static Class class$org$dsi$ifc$waveplayer$DSIWavePlayer;
    static Class class$org$dsi$ifc$audio$DSIAudioManagement;
    static Class class$org$dsi$ifc$waveplayer$DSIWavePlayerListener;
    static Class class$org$dsi$ifc$audio$DSIAudioManagementListener;
    static Class class$de$vw$mib$sound$asl$ASLSoundWaveplayer;

    protected void initDsi() {
        DSIProxy dSIProxy = DSIProxyFactory.getDSIProxyAPI().getDSIProxy();
        this.dsiWavePlayer = (DSIWavePlayer)dSIProxy.getService((Target)this, class$org$dsi$ifc$waveplayer$DSIWavePlayer == null ? (class$org$dsi$ifc$waveplayer$DSIWavePlayer = HsmSoundWaveplayerHandling.class$("org.dsi.ifc.waveplayer.DSIWavePlayer")) : class$org$dsi$ifc$waveplayer$DSIWavePlayer, 1);
        this.dsiAudioManagement = (DSIAudioManagement)dSIProxy.getService((Target)this, class$org$dsi$ifc$audio$DSIAudioManagement == null ? (class$org$dsi$ifc$audio$DSIAudioManagement = HsmSoundWaveplayerHandling.class$("org.dsi.ifc.audio.DSIAudioManagement")) : class$org$dsi$ifc$audio$DSIAudioManagement);
        this.dsiWavePlayerListener = (DSIWavePlayerListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$waveplayer$DSIWavePlayerListener == null ? (class$org$dsi$ifc$waveplayer$DSIWavePlayerListener = HsmSoundWaveplayerHandling.class$("org.dsi.ifc.waveplayer.DSIWavePlayerListener")) : class$org$dsi$ifc$waveplayer$DSIWavePlayerListener);
        this.dsiAudioManagementListener = (DSIAudioManagementListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$audio$DSIAudioManagementListener == null ? (class$org$dsi$ifc$audio$DSIAudioManagementListener = HsmSoundWaveplayerHandling.class$("org.dsi.ifc.audio.DSIAudioManagementListener")) : class$org$dsi$ifc$audio$DSIAudioManagementListener);
        dSIProxy.addResponseListener((Target)this, class$org$dsi$ifc$waveplayer$DSIWavePlayerListener == null ? (class$org$dsi$ifc$waveplayer$DSIWavePlayerListener = HsmSoundWaveplayerHandling.class$("org.dsi.ifc.waveplayer.DSIWavePlayerListener")) : class$org$dsi$ifc$waveplayer$DSIWavePlayerListener, 1, (DSIListener)this.dsiWavePlayerListener);
    }

    public HsmSoundWaveplayerHandling(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
        this.stateInit = new StateSoundWaveplayerHandlingInit(this, this.hsm, "SoundWaveplayerHandlingInit", this.getWorkStateParent());
        this.stateWaveplayerMain = new StateWaveplayerHandlingMain(this, this.hsm, "SoundWaveplayerHandlingMain", this.stateInit);
        this.stateWaveplayerIdle = new StateWaveplayerHandlingIdle(this, this.hsm, "SoundWaveplayerHandlingIdle", this.stateWaveplayerMain);
        this.stateWaveplayerTriggering = new StateWaveplayerHandlingTriggering(this, this.hsm, "SoundWaveplayerHandlingTriggering", this.stateWaveplayerMain);
        this.stateWaveplayerTriggeringTrigger = new StateWaveplayerTriggeringTrigger(this, this.hsm, "SoundWaveplayerHandlingTriggering", this.stateWaveplayerTriggering);
        this.stateWaveplayerTriggeringTriggerDefaultTone = new StateWaveplayerHandlingTriggeringTriggerDefaultTone(this, this.hsm, "SoundWaveplayerHandlingTriggering", this.stateWaveplayerTriggering);
        this.stateWaveplayerActive = new StateWaveplayerHandlingActive(this, this.hsm, "SoundWaveplayerHandlingActive", this.stateWaveplayerMain);
        this.stateWaveplayerAborting = new StateWaveplayerHandlingAborting(this, this.hsm, "SoundWaveplayerHandlingAborting", this.stateWaveplayerMain);
        this.stateWaveplayerConnecting = new StateWaveplayerHandlingConnecting(this, this.hsm, "SoundWaveplayerHandlingConnecting", this.stateWaveplayerMain);
        this.stateWaveplayerTonesetting = new StateWaveplayerHandlingTonesetting(this, this.hsm, "SoundWaveplayerHandlingTonesetting", this.stateWaveplayerMain);
        this.stateWaveplayerFading = new StateWaveplayerHandlingFading(this, this.hsm, "SoundWaveplayerHandlingFading", this.stateWaveplayerMain);
        this.stateWaveplayerDisconnecting = new StateWaveplayerHandlingDisconnecting(this, this.hsm, "SoundWaveplayerHandlingDisconnecting", this.stateWaveplayerMain);
        this.pendingSystemBeep = null;
        this.EV_RESPONSE_TONE_NAVPOI_CONNECTION_SET = 100001;
        this.EV_RESPONSE_TONE_NAVPOI_FADEDIN = 100002;
        this.EV_RESPONSE_TONE_NAVPOI_CONNECTION_RELEASED = 100003;
        if (ServiceManager.bundleContext != null) {
            ServiceManager.bundleContext.registerService((class$de$vw$mib$sound$asl$ASLSoundWaveplayer == null ? (class$de$vw$mib$sound$asl$ASLSoundWaveplayer = HsmSoundWaveplayerHandling.class$("de.vw.mib.sound.asl.ASLSoundWaveplayer")) : class$de$vw$mib$sound$asl$ASLSoundWaveplayer).getName(), (Object)this, null);
        }
    }

    protected HsmState getDefaultState() {
        return this.stateInit;
    }

    public int getDefaultTargetId() {
        return 1390003;
    }

    int getPlayTone(EventGeneric eventGeneric) throws GenericEventException {
        int n = 13;
        switch (eventGeneric.getReceiverEventId()) {
            case 0x400004EE: {
                n = this.getPlayToneSetter(eventGeneric);
                break;
            }
            case 4000038: {
                n = this.getPlayToneASL(eventGeneric);
                break;
            }
        }
        return n;
    }

    int getPlayToneSetter(EventGeneric eventGeneric) throws GenericEventException {
        int n = 13;
        boolean bl = eventGeneric.contains(0);
        if (bl) {
            int n2 = eventGeneric.getInt(0);
            if (n2 == 0) {
                n = 15;
            } else if (n2 == 2) {
                n = 16;
            } else if (n2 == 1) {
                n = 14;
            } else if (n2 == 3) {
                n = 21;
            } else if (n2 == 4) {
                n = 13;
            } else if (n2 == 5) {
                n = 17;
            }
        }
        return n;
    }

    int getPlayToneASL(EventGeneric eventGeneric) throws GenericEventException {
        int n = 13;
        boolean bl = eventGeneric.contains(0);
        if (bl) {
            int n2 = eventGeneric.getInt(0);
            switch (n2) {
                case 0: {
                    n = 15;
                    break;
                }
                case 1: {
                    n = 14;
                    break;
                }
                case 2: {
                    n = 16;
                    break;
                }
                case 3: {
                    n = 21;
                    break;
                }
                case 4: {
                    n = 13;
                    break;
                }
                case 5: {
                    n = 17;
                    break;
                }
                default: {
                    n = 13;
                }
            }
        }
        return n;
    }

    boolean isStaticConnectionTone(int n) {
        boolean bl = true;
        if (n == 21) {
            bl = false;
        }
        return bl;
    }

    public void playButtonPressedTone() {
        this.triggerObserver(0x400004EE, ServiceManager.mGenericEventFactory.newEvent());
    }

    public void playButtonReleasedTone() {
        this.triggerObserver(0x400004EE, ServiceManager.mGenericEventFactory.newEvent());
    }

    static Class class$(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new NoClassDefFoundError().initCause(classNotFoundException);
        }
    }

    public class StateWaveplayerHandlingIdle
    extends AbstractHsmState {
        private HsmSoundWaveplayerHandling target;
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingIdle(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 2: {
                    break;
                }
                case 3: {
                    if (this.target.pendingSystemBeep == null) break;
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("SoundWaveplayerHandlingIdle.Start: play pending Beep ").append(this.this$0.getPlayTone(this.target.pendingSystemBeep)).log();
                    }
                    if (this.this$0.isStaticConnectionTone(newPlayTone = this.this$0.getPlayTone(this.target.pendingSystemBeep))) {
                        this.trans(this.this$0.stateWaveplayerTonesetting);
                    } else {
                        this.trans(this.this$0.stateWaveplayerConnecting);
                    }
                    this.target.pendingSystemBeep.setBlocked(false);
                    this.this$0.sendBack(this.target.pendingSystemBeep);
                    this.target.pendingSystemBeep = null;
                    break;
                }
                case 4000038: 
                case 0x400004EE: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("SoundWaveplayerHandlingIdle: received CreateBeep ToneId ").append(this.this$0.getPlayTone(eventGeneric)).log();
                    }
                    if (this.target.getHsm().isActive(this.this$0.stateWaveplayerIdle)) {
                        newPlayTone = this.this$0.getPlayTone(eventGeneric);
                        if (this.this$0.isStaticConnectionTone(newPlayTone)) {
                            this.trans(this.this$0.stateWaveplayerTonesetting);
                            break;
                        }
                        this.trans(this.this$0.stateWaveplayerConnecting);
                        break;
                    }
                    this.this$0.info(this.target.getHsm().getState().getName() + "++SoundWaveplayerHandlingIdle ************* UNEXPECTED CreateBeep " + eventGeneric);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiWavePlayerUpdateAudioRequest(int n, int n2) {
            switch (n) {
                default: 
            }
            this.this$0.warn("SoundWaveplayerHandlingIdle: Unexpected player state " + n + "!");
        }

        public void dsiAudioManagementAsyncException(int n, String string, int n2) {
            this.this$0.trace("[error]ASYNC:ErrorCode[" + n + "] Text:'" + string + "' RequestId[" + n2 + "]");
        }
    }

    public class StateWaveplayerHandlingMain
    extends AbstractHsmState {
        private HsmSoundWaveplayerHandling target;
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingMain(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 4000038: 
                case 0x400004EE: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append(this.target.getHsm().getState().getName()).append("---SoundWaveplayerHandlingMain: buffering Beep ").append(this.this$0.getPlayTone(eventGeneric)).log();
                    }
                    eventGeneric.setBlocked(true);
                    this.target.pendingSystemBeep = eventGeneric;
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }
    }

    public class StateWaveplayerHandlingActive
    extends AbstractHsmState {
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingActive(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            return this.myParent;
        }

        public void dsiWavePlayerUpdateAudioRequest(int n, int n2) throws Exception {
            switch (n) {
                case 1: {
                    if (this.this$0.isStaticConnectionTone(actPlayTone)) {
                        this.trans(this.this$0.stateWaveplayerIdle);
                        break;
                    }
                    this.trans(this.this$0.stateWaveplayerDisconnecting);
                    break;
                }
                default: {
                    this.this$0.warn("SoundWaveplayerHandlingActive: Unexpected player state " + n + "!");
                }
            }
        }
    }

    public class StateWaveplayerHandlingFading
    extends AbstractHsmState {
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingFading(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("SoundWaveplayerHandlingFading: start").log();
                    }
                    EventGeneric eventGeneric2 = ServiceManager.mGenericEventFactory.newEvent(4000003);
                    eventGeneric2.setInt(0, 235);
                    eventGeneric2.setSenderEventId(100002);
                    this.this$0.send(eventGeneric2);
                    break;
                }
                case 100002: {
                    if (0 == eventGeneric.getResult()) {
                        if (this.this$0.isTraceEnabled()) {
                            this.this$0.trace().append("SoundWaveplayerHandlingFading: connection TONE_NAV_POI fadedIn, going to trigger.").log();
                        }
                        this.trans(this.this$0.stateWaveplayerTriggeringTrigger);
                        break;
                    }
                    this.this$0.warn().append("SoundWaveplayerHandlingFading: can not fade to connection TONE_NAV_POI; going to disconnecting.").log();
                    this.trans(this.this$0.stateWaveplayerDisconnecting);
                    break;
                }
                case 4000015: {
                    int n = eventGeneric.getInt(0);
                    if (n != 235) break;
                    this.this$0.trace("SoundWaveplayerHandlingFading: connection NAV_POI_TONE stoped, going to idle.");
                    this.trans(this.this$0.stateWaveplayerIdle);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }
    }

    public class StateWaveplayerHandlingAborting
    extends AbstractHsmState {
        EventGeneric playEvent;
        private HsmSoundWaveplayerHandling target;
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingAborting(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
            this.playEvent = null;
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    this.abortPlaying();
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiWavePlayerUpdateAudioRequest(int n, int n2) throws Exception {
            switch (n) {
                case 0: {
                    break;
                }
                case 1: {
                    this.trans(this.this$0.stateWaveplayerIdle);
                    if (this.playEvent == null) break;
                    this.this$0.send(this.playEvent);
                    this.playEvent = null;
                    break;
                }
                default: {
                    this.this$0.warn("SoundWaveplayerHandlingAborting: Unexpected player state " + n + "!");
                }
            }
        }

        private void abortPlaying() {
            this.target.dsiWavePlayer.audioTrigger(2);
        }
    }

    public class StateSoundWaveplayerHandlingInit
    extends AbstractHsmState {
        private HsmSoundWaveplayerHandling target;
        private final HsmSoundWaveplayerHandling this$0;

        public StateSoundWaveplayerHandlingInit(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 2: {
                    this.target.initDsi();
                    this.target.dsiAudioManagement.setNotification(1, this.this$0.dsiAudioManagementListener);
                    this.target.dsiWavePlayer.setNotification(2, (DSIListener)this.this$0.dsiWavePlayerListener);
                    this.initFromPersistence();
                    this.installProfileChangeListener();
                    break;
                }
                case 4: {
                    break;
                }
                case 3: {
                    break;
                }
                case 1073743082: {
                    int n = eventGeneric.getInt(0);
                    this.handleTouchscreenFeedback(n == 0);
                    break;
                }
                case 4300013: {
                    this.handleTouchscreenFeedback(false);
                    break;
                }
                case 4300062: {
                    this.initFromPersistence();
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiAudioManagementUpdateAMAvailable(int n, int n2, int n3) throws Exception {
            if (n == 3) {
                if (!this.target.getHsm().isActive(this.this$0.stateWaveplayerIdle)) {
                    this.trans(this.this$0.stateWaveplayerIdle);
                }
            } else {
                this.target.pendingSystemBeep = null;
                if (!this.target.getHsm().getState().equals(this.this$0.stateInit)) {
                    this.trans(this.this$0.stateInit);
                }
            }
        }

        void initFromPersistence() {
            boolean bl = ASLSystemFactory.getSystemApi().getSharedSystemCommonPersistence().isAcousticTouchscreenFeedback();
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1467, (boolean)bl);
            ServiceManager.soundWaveplayer.setPlayerEnabled(bl);
        }

        private void handleTouchscreenFeedback(boolean bl) throws Exception {
            ASLSystemFactory.getSystemApi().getSharedSystemCommonPersistence().setAcousticTouchscreenFeedback(bl);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1467, (boolean)bl);
            ServiceManager.soundWaveplayer.setPlayerEnabled(bl);
            if (!(bl || this.target.getHsm().getState().equals(this.this$0.stateInit) || this.target.getHsm().getState().equals(this.this$0.stateWaveplayerIdle))) {
                this.trans(this.this$0.stateWaveplayerIdle);
            }
        }

        private void installProfileChangeListener() {
            ASLSystemFactory.getSystemApi().getSharedSystemCommonPersistence().addProfileChangeListener((ProfileChangeListener)new AbstractProfileChangeHandler(this){
                private final StateSoundWaveplayerHandlingInit this$1;
                {
                    this.this$1 = stateSoundWaveplayerHandlingInit;
                }

                protected void prepareForProfileChange() {
                    this.notifyReadyForProfileSwitch();
                }

                protected void changeProfile() {
                    this.this$1.initFromPersistence();
                    this.notifyProfileChanged(true);
                }
            });
        }
    }

    public class StateWaveplayerTriggeringTrigger
    extends AbstractHsmState {
        private HsmSoundWaveplayerHandling target;
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerTriggeringTrigger(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    this.target.dsiWavePlayer.audioTrigger(0);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiWavePlayerAudioTriggerResponse(int n) throws Exception {
            switch (n) {
                case 5: 
                case 6: 
                case 7: 
                case 9: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("[HsmSoundWaveplayerHandling] audioTriggerResponse Error: ").append(n).log();
                    }
                    if (this.this$0.isStaticConnectionTone(actPlayTone)) {
                        this.trans(this.this$0.stateWaveplayerIdle);
                        break;
                    }
                    this.this$0.warn().append("SoundWaveplayerHandlingTrigger: can not play TONE_NAV_POI; going to disconnecting.").log();
                    this.trans(this.this$0.stateWaveplayerDisconnecting);
                    break;
                }
            }
        }
    }

    public class StateWaveplayerHandlingConnecting
    extends AbstractHsmState {
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingConnecting(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("SoundWaveplayerHandlingConnecting: start").log();
                    }
                    EventGeneric eventGeneric2 = ServiceManager.mGenericEventFactory.newEvent(4000002);
                    eventGeneric2.setInt(0, 235);
                    eventGeneric2.setBoolean(1, true);
                    eventGeneric2.setSenderEventId(100001);
                    this.this$0.send(eventGeneric2);
                    break;
                }
                case 100001: {
                    if (0 == eventGeneric.getResult()) {
                        if (this.this$0.isTraceEnabled()) {
                            this.this$0.trace().append("SoundWaveplayerHandlingConnecting: connection TONE_NAV_POI set, going to tonesetting.").log();
                        }
                        this.trans(this.this$0.stateWaveplayerTonesetting);
                        break;
                    }
                    this.this$0.warn().append("SoundWaveplayerHandlingConnecting: can not set connection TONE_NAV_POI; going to idle.").log();
                    this.trans(this.this$0.stateWaveplayerIdle);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }
    }

    public class StateWaveplayerHandlingTriggering
    extends AbstractHsmState {
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingTriggering(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            return this.myParent;
        }

        public void dsiWavePlayerUpdateAudioRequest(int n, int n2) throws Exception {
            switch (n) {
                case 1: {
                    break;
                }
                case 0: {
                    this.trans(this.this$0.stateWaveplayerActive);
                    break;
                }
                default: {
                    this.this$0.warn("SoundWaveplayerHandlingTriggering: Unexpected player state " + n + "!");
                }
            }
        }
    }

    public class StateWaveplayerHandlingTonesetting
    extends AbstractHsmState {
        private HsmSoundWaveplayerHandling target;
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingTonesetting(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("SoundWaveplayerHandlingTonesetting: start").log();
                    }
                    this.setPlayTone();
                    if (this.this$0.isStaticConnectionTone(newPlayTone)) {
                        this.trans(this.this$0.stateWaveplayerTriggeringTrigger);
                        break;
                    }
                    this.trans(this.this$0.stateWaveplayerFading);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        private void setPlayTone() throws GenericEventException {
            if (newPlayTone != actPlayTone) {
                this.target.dsiWavePlayer.setPlayTone(newPlayTone);
                actPlayTone = newPlayTone;
            }
        }
    }

    public class StateWaveplayerHandlingDisconnecting
    extends AbstractHsmState {
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingDisconnecting(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("SoundWaveplayerHandlingDisconnecting: start").log();
                    }
                    EventGeneric eventGeneric2 = ServiceManager.mGenericEventFactory.newEvent(4000004);
                    eventGeneric2.setInt(0, 235);
                    eventGeneric2.setSenderEventId(100003);
                    this.this$0.send(eventGeneric2);
                    break;
                }
                case 100003: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("SoundWaveplayerHandlingDisconnecting: connection TONE_NAV_POI released, going to idle.").log();
                    }
                    this.trans(this.this$0.stateWaveplayerIdle);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }
    }

    public class StateWaveplayerHandlingTriggeringTriggerDefaultTone
    extends AbstractHsmState {
        private HsmSoundWaveplayerHandling target;
        private final HsmSoundWaveplayerHandling this$0;

        public StateWaveplayerHandlingTriggeringTriggerDefaultTone(HsmSoundWaveplayerHandling hsmSoundWaveplayerHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundWaveplayerHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    this.target.dsiWavePlayer.audioTriggerDefaultTone(0);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiWavePlayerAudioTriggerResponse(int n) throws Exception {
            switch (n) {
                case 5: 
                case 6: 
                case 7: 
                case 9: {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("[HsmSoundWaveplayerHandling] audioTriggerResponse Error: ").append(n).log();
                    }
                    if (this.this$0.isStaticConnectionTone(actPlayTone)) {
                        this.trans(this.this$0.stateWaveplayerIdle);
                        break;
                    }
                    this.this$0.warn().append("SoundWaveplayerHandlingTriggerDefault: can not play TONE_NAV_POI; going to disconnecting.").log();
                    this.trans(this.this$0.stateWaveplayerDisconnecting);
                    break;
                }
            }
        }
    }
}
