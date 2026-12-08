/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.api.speechengine.PromptEngine
 *  de.vw.mib.asl.api.system.ASLSystemFactory
 *  de.vw.mib.asl.api.system.valetparking.ValetParkingCallback
 *  de.vw.mib.asl.api.system.valetparking.ValetParkingListener
 *  de.vw.mib.asl.api.system.valetparking.ValetParkingListenerAdapter
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory
 *  de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory
 *  de.vw.mib.asl.framework.api.framework.Services
 *  de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory
 *  de.vw.mib.asl.framework.internal.framework.ServiceManager
 *  de.vw.mib.collections.ints.IntIterator
 *  de.vw.mib.collections.ints.IntObjectOptHashMap
 *  de.vw.mib.collections.ints.IntOptHashSet
 *  de.vw.mib.collections.ints.IntSet
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEventException
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.Target
 *  de.vw.mib.genericevents.TimerServer
 *  de.vw.mib.genericevents.hsm.AbstractHsmState
 *  de.vw.mib.genericevents.hsm.Hsm
 *  de.vw.mib.genericevents.hsm.HsmState
 *  org.dsi.ifc.base.DSIListener
 *  org.dsi.ifc.powermanagement.DSIPowerManagement
 *  org.dsi.ifc.powermanagement.DSIPowerManagementListener
 *  org.osgi.framework.BundleContext
 *  org.osgi.framework.ServiceReference
 *  org.osgi.util.tracker.ServiceTracker
 *  org.osgi.util.tracker.ServiceTrackerCustomizer
 */
package de.vw.mib.asl.internal.sound;

import de.vw.mib.asl.api.speechengine.PromptEngine;
import de.vw.mib.asl.api.system.ASLSystemFactory;
import de.vw.mib.asl.api.system.valetparking.ValetParkingCallback;
import de.vw.mib.asl.api.system.valetparking.ValetParkingListener;
import de.vw.mib.asl.api.system.valetparking.ValetParkingListenerAdapter;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory;
import de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory;
import de.vw.mib.asl.framework.api.framework.Services;
import de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory;
import de.vw.mib.asl.framework.internal.framework.ServiceManager;
import de.vw.mib.asl.internal.sound.ASLSoundData;
import de.vw.mib.asl.internal.sound.AbstractASLHsmSoundTarget;
import de.vw.mib.asl.internal.sound.SoundUtil;
import de.vw.mib.asl.internal.sound.has.SoundHASUpdater;
import de.vw.mib.asl.internal.sound.has.SoundHAServicesAdapterImpl;
import de.vw.mib.collections.ints.IntIterator;
import de.vw.mib.collections.ints.IntObjectOptHashMap;
import de.vw.mib.collections.ints.IntOptHashSet;
import de.vw.mib.collections.ints.IntSet;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEventException;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.Target;
import de.vw.mib.genericevents.TimerServer;
import de.vw.mib.genericevents.hsm.AbstractHsmState;
import de.vw.mib.genericevents.hsm.Hsm;
import de.vw.mib.genericevents.hsm.HsmState;
import org.dsi.ifc.audio.DSIAudioManagement;
import org.dsi.ifc.audio.DSIAudioManagementListener;
import org.dsi.ifc.audio.DSISound;
import org.dsi.ifc.audio.DSISoundListener;
import org.dsi.ifc.base.DSIListener;
import org.dsi.ifc.powermanagement.DSIPowerManagement;
import org.dsi.ifc.powermanagement.DSIPowerManagementListener;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTracker;
import org.osgi.util.tracker.ServiceTrackerCustomizer;

public final class HsmSoundConnectionHandling
extends AbstractASLHsmSoundTarget {
    static IntObjectOptHashMap pendingConnectionMap = new IntObjectOptHashMap(10);
    static IntObjectOptHashMap connectionsOnStackMap = new IntObjectOptHashMap(10);
    static IntObjectOptHashMap pendingReleaseConnectionMap = new IntObjectOptHashMap(10);
    static IntSet lockedConnections = new IntOptHashSet(3);
    static IntSet volumeLockedConnectionsExplicitASL = new IntOptHashSet(3);
    static IntSet volumeLockedConnectionsAll = new IntOptHashSet(3);
    static IntObjectOptHashMap startedMuteSymbolConnections = new IntObjectOptHashMap(3);
    static IntOptHashSet startedSoundControlledConnections = new IntOptHashSet(3);
    static EventGeneric pendingSetEntertainmentConnectionEvent = null;
    private static final int CONNECTION_UNDEFINED = -1;
    static int currentConnection = -1;
    static int currentEntConnection = -1;
    static int previousEntConnection = -1;
    static IntSet pendingFadeToConnections = new IntOptHashSet(3);
    static int lastFadedInConnection = -1;
    static int releaseVolumelockRunningOnConnection = -1;
    static int pendingResponseOnLoweringConnection = -1;
    static boolean standby = true;
    static int muteActive = 0;
    static boolean initialStartup = true;
    static boolean systemSoundAudible = false;
    static boolean currentMutePinState = false;
    static boolean currentTheftProtectionActive = false;
    static boolean widebandTriggerOngoing = false;
    static boolean widebandOn;
    static EventGeneric setWidebandEvent;
    static boolean currentValetparkingMuteActive;
    protected final int EV_SOUND_SEND_DELAYED_RESTORE_IF_APPLICABLE;
    protected static final int EV_SOUND_MISSING_ANSWER_REQUEST_ENT_CONN = 100002;
    protected final int EV_SOUND_MISSING_ANSWER_REQUEST_ENT_CONN_P0_CONNECTION_INT;
    protected final int SOUND_MISSING_ANSWER_REQUEST_ENT_CONN_TIMER;
    protected final int EV_SOUND_SET_MUTE_VALETPARKING;
    protected final int EV_SOUND_SET_MUTE_VALETPARKING_P0_BOOLEAN;
    static EventGeneric pendingEntConnectionEvent;
    static int pendingEntConnection;
    static int lastRequestedEntCon;
    ValetParkingListener valetParkingListener;
    protected DSIAudioManagement dsiAudioManagement;
    protected DSISound dsiSound;
    protected DSIAudioManagementListener dsiAudioManagementListener;
    protected DSISoundListener dsiSoundListener;
    protected DSIPowerManagement dsiPowerManagement;
    protected DSIPowerManagementListener dsiPowerManagementListener;
    protected final HsmState stateInit;
    protected final HsmState stateConnectionHandling;
    HsmSoundConnectionHandling target;
    private boolean androidAutoAudible;
    private boolean carPlayAudible;
    private boolean mirrorLinkAudible;
    private boolean baiduCarLifeAudible;
    private boolean mediaAudible;
    private boolean radioAudible;
    boolean redirectMuteToMedia;
    boolean userMuteStarted;
    boolean userMuteActive;
    static boolean isPowerstateOnTelOrStandby;
    static boolean requestMuteStandbyProcessing;
    static int suspendedFadeToConnection;
    static Class class$org$dsi$ifc$audio$DSIAudioManagement;
    static Class class$org$dsi$ifc$audio$DSISound;
    static Class class$org$dsi$ifc$powermanagement$DSIPowerManagement;
    static Class class$org$dsi$ifc$audio$DSIAudioManagementListener;
    static Class class$org$dsi$ifc$audio$DSISoundListener;
    static Class class$org$dsi$ifc$powermanagement$DSIPowerManagementListener;
    static Class class$de$vw$mib$asl$api$speechengine$PromptEngine;

    protected void initDSI() {
        DSIProxy dSIProxy = DSIProxyFactory.getDSIProxyAPI().getDSIProxy();
        this.dsiAudioManagement = (DSIAudioManagement)dSIProxy.getService((Target)this, class$org$dsi$ifc$audio$DSIAudioManagement == null ? (class$org$dsi$ifc$audio$DSIAudioManagement = HsmSoundConnectionHandling.class$("org.dsi.ifc.audio.DSIAudioManagement")) : class$org$dsi$ifc$audio$DSIAudioManagement);
        this.dsiSound = (DSISound)dSIProxy.getService((Target)this, class$org$dsi$ifc$audio$DSISound == null ? (class$org$dsi$ifc$audio$DSISound = HsmSoundConnectionHandling.class$("org.dsi.ifc.audio.DSISound")) : class$org$dsi$ifc$audio$DSISound);
        this.dsiPowerManagement = (DSIPowerManagement)dSIProxy.getService((Target)this, class$org$dsi$ifc$powermanagement$DSIPowerManagement == null ? (class$org$dsi$ifc$powermanagement$DSIPowerManagement = HsmSoundConnectionHandling.class$("org.dsi.ifc.powermanagement.DSIPowerManagement")) : class$org$dsi$ifc$powermanagement$DSIPowerManagement);
        this.dsiAudioManagementListener = (DSIAudioManagementListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$audio$DSIAudioManagementListener == null ? (class$org$dsi$ifc$audio$DSIAudioManagementListener = HsmSoundConnectionHandling.class$("org.dsi.ifc.audio.DSIAudioManagementListener")) : class$org$dsi$ifc$audio$DSIAudioManagementListener);
        this.dsiSoundListener = (DSISoundListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$audio$DSISoundListener == null ? (class$org$dsi$ifc$audio$DSISoundListener = HsmSoundConnectionHandling.class$("org.dsi.ifc.audio.DSISoundListener")) : class$org$dsi$ifc$audio$DSISoundListener);
        this.dsiPowerManagementListener = (DSIPowerManagementListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$powermanagement$DSIPowerManagementListener == null ? (class$org$dsi$ifc$powermanagement$DSIPowerManagementListener = HsmSoundConnectionHandling.class$("org.dsi.ifc.powermanagement.DSIPowerManagementListener")) : class$org$dsi$ifc$powermanagement$DSIPowerManagementListener);
        dSIProxy.addResponseListener((Target)this, class$org$dsi$ifc$audio$DSIAudioManagementListener == null ? (class$org$dsi$ifc$audio$DSIAudioManagementListener = HsmSoundConnectionHandling.class$("org.dsi.ifc.audio.DSIAudioManagementListener")) : class$org$dsi$ifc$audio$DSIAudioManagementListener, (DSIListener)this.dsiAudioManagementListener);
        dSIProxy.addResponseListener((Target)this, class$org$dsi$ifc$audio$DSISoundListener == null ? (class$org$dsi$ifc$audio$DSISoundListener = HsmSoundConnectionHandling.class$("org.dsi.ifc.audio.DSISoundListener")) : class$org$dsi$ifc$audio$DSISoundListener, (DSIListener)this.dsiSoundListener);
    }

    void clearPendingMapsAndConnections() throws GenericEventException {
        pendingConnectionMap.clear();
        connectionsOnStackMap.clear();
        pendingReleaseConnectionMap.clear();
        lockedConnections.clear();
        volumeLockedConnectionsAll.clear();
        volumeLockedConnectionsExplicitASL.clear();
        startedMuteSymbolConnections.clear();
        HsmSoundConnectionHandling.writeIntegerToDatapool((int)1509, (int)0);
        this.broadcastMuteSymbolActive(false);
        HsmSoundConnectionHandling.writeBooleanToDatapool((int)3538, (boolean)false);
        pendingFadeToConnections.clear();
        pendingEntConnectionEvent = null;
        suspendedFadeToConnection = -1;
        currentConnection = -1;
        pendingEntConnection = -1;
        previousEntConnection = -1;
        lastRequestedEntCon = -1;
        this.baiduCarLifeAudible = false;
        this.radioAudible = false;
        this.mediaAudible = false;
        this.mirrorLinkAudible = false;
        this.carPlayAudible = false;
        this.androidAutoAudible = false;
        this.sendEntContextNotAudible();
        this.stopTimer(100002);
    }

    void handleStopMuteSymbolConnections(int n) {
        if (startedMuteSymbolConnections.containsKey(n)) {
            startedMuteSymbolConnections.remove(n);
            if (startedMuteSymbolConnections.isEmpty()) {
                HsmSoundConnectionHandling.writeIntegerToDatapool((int)1509, (int)0);
                this.broadcastMuteSymbolActive(false);
            }
        }
        if (n == 8 && systemSoundAudible) {
            this.trace("[HsmSoundConnectionHandling.ConnectionHandling] remove MUTE_USER from persistence");
            ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().setUserMuteStarted(0);
            ASLSoundData.persistence.setUserMuteActive(false);
        }
    }

    void handleStartMuteSymbolConnections(int n) {
        switch (n) {
            case 6: 
            case 8: 
            case 205: {
                startedMuteSymbolConnections.put(n, null);
                HsmSoundConnectionHandling.writeIntegerToDatapool((int)1509, (int)1);
                this.broadcastMuteSymbolActive(true);
                break;
            }
        }
        if (n == 8) {
            this.trace("[HsmSoundConnectionHandling.ConnectionHandling] store MUTE_USER in persistence");
            ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().setUserMuteStarted(1);
            ASLSoundData.persistence.setUserMuteActive(true);
        }
    }

    void broadcastMuteSymbolActive(boolean bl) {
        EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent();
        eventGeneric.setBoolean(0, bl);
        this.triggerObserver(4000020, eventGeneric);
        SoundHASUpdater.setVolumeContainerEntertainmentMuted(bl);
    }

    void handleStartSoundControlledConnections(int n) {
        switch (n) {
            case 210: {
                startedSoundControlledConnections.add(n);
                HsmSoundConnectionHandling.writeBooleanToDatapool((int)3538, (boolean)true);
                break;
            }
            case 205: 
            case 260: 
            case 261: {
                startedSoundControlledConnections.add(n);
                break;
            }
        }
        this.setWidebandSpeech(n);
    }

    void setWidebandSpeech(int n) {
        if (n == 106 && setWidebandEvent != null) {
            this.dsiSound.setWidebandSpeech(1, widebandOn);
            setWidebandEvent = null;
        }
    }

    void handleStopSoundControlledConnections(int n) {
        switch (n) {
            case 210: {
                HsmSoundConnectionHandling.writeBooleanToDatapool((int)3538, (boolean)false);
                break;
            }
        }
        if (startedSoundControlledConnections.contains(n)) {
            startedSoundControlledConnections.remove(n);
        }
    }

    void handledAnsweredEntConn(int n, boolean bl) throws GenericEventException {
        if (SoundUtil.isEntSource(n)) {
            if (lastRequestedEntCon == n && !bl) {
                this.stopTimer(100002);
            }
            if (pendingEntConnection == n) {
                if (bl) {
                    ServiceManager.logger2.error(4).append("Entertainment request has NOT been answered for too long! Reset pending connection ").append(n).log();
                } else if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("Entertainment request has been answered. Reset pending connection!").log();
                }
                pendingEntConnectionEvent = null;
                pendingEntConnection = -1;
            } else if (pendingEntConnectionEvent != null) {
                pendingConnectionMap.put(pendingEntConnection, (Object)pendingEntConnectionEvent);
                this.requestConnection(pendingEntConnection);
                pendingEntConnectionEvent = null;
                if (bl) {
                    ServiceManager.logger2.error(4).append("Entertainment request has NOT been answered for too long! Request pending: ").append(pendingEntConnection).log();
                } else if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("Entertainment request has been answered. Request pending: ").append(pendingEntConnection).log();
                }
            }
        }
    }

    void handleStartConnection(int n) throws GenericEventException {
        if (this.isTraceEnabled()) {
            this.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSIAUDIOMANAGEMENT_STARTCONNECTION: ").append(n).log();
        }
        if (ServiceManager.logger2.isTraceEnabled(4)) {
            ServiceManager.logger2.trace(4).append("startConnection: ").append(n).log();
        }
        EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent();
        eventGeneric.setInt(0, n);
        this.target.triggerObserver(4000024, eventGeneric);
        this.handleStartMuteSymbolConnections(n);
        this.handleStartSoundControlledConnections(n);
        if (n == 8) {
            this.sendUserMuteActive(true, this.userMuteActive);
            this.userMuteStarted = true;
        }
        if (SoundUtil.isEntSource(n)) {
            this.sendMediaAudible(SoundUtil.isMediaSource(n) || n == 9);
            this.sendRadioAudible(SoundUtil.isRadioEntertainmentSource(n));
            this.sendMirrorLinkAudible(SoundUtil.isMirrorlinkEntertainmentSource(n));
            this.sendCarPlayAudible(SoundUtil.isCarPlayEntertainmentSource(n));
            this.sendAndroidAutoAudible(SoundUtil.isAndroidAutoEntertainmentSource(n));
            this.sendBaiduCarLifeAudible(SoundUtil.isBaiduEntertainmentSource(n));
        }
        this.checkRequestMuteStandbyProcessingDoneAndFadeToSuspended(n);
        this.checkVolumeLockedEntertainmentUnderNonVolumeFocusConnection(n);
        this.setPendingResponseOnLoweringConnection(n, false);
        if (!SoundUtil.isConnectionNeedFadeTo(n)) {
            this.checkForSentBackAndExecuteIfIndicated(n);
        } else {
            pendingFadeToConnections.add(n);
            if (!volumeLockedConnectionsExplicitASL.contains(n)) {
                this.setVolumelock(n, true);
            }
            if (!this.preventFadeTo(n)) {
                if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("startConnection: not sending back now because not pending! ").append(n).log();
                }
                if (n != 9) {
                    this.doFadeToConnection(n);
                }
                this.checkUnrequestedAnnouncementAndSendIfIndicated(n);
            } else {
                if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("startConnection: preventing fadeTo! ").log();
                }
                this.checkForSentBackAndExecuteIfIndicated(n);
            }
        }
        this.handledAnsweredEntConn(n, false);
    }

    void sendMediaAudible(boolean bl) throws GenericEventException {
        if (this.mediaAudible != bl) {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000016);
            eventGeneric.setBoolean(0, bl);
            this.send(eventGeneric);
            this.mediaAudible = bl;
        }
    }

    void sendMirrorLinkAudible(boolean bl) throws GenericEventException {
        if (this.mirrorLinkAudible != bl) {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000043);
            eventGeneric.setBoolean(0, bl);
            this.send(eventGeneric);
            this.mirrorLinkAudible = bl;
        }
    }

    void sendCarPlayAudible(boolean bl) throws GenericEventException {
        if (this.carPlayAudible != bl) {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000044);
            eventGeneric.setBoolean(0, bl);
            this.send(eventGeneric);
            this.carPlayAudible = bl;
        }
    }

    void sendAndroidAutoAudible(boolean bl) throws GenericEventException {
        if (this.androidAutoAudible != bl) {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000045);
            eventGeneric.setBoolean(0, bl);
            this.send(eventGeneric);
            this.androidAutoAudible = bl;
        }
    }

    void sendRadioAudible(boolean bl) throws GenericEventException {
        if (this.radioAudible != bl) {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000039);
            eventGeneric.setBoolean(0, bl);
            this.send(eventGeneric);
            this.radioAudible = bl;
        }
    }

    void sendBaiduCarLifeAudible(boolean bl) throws GenericEventException {
        if (this.baiduCarLifeAudible != bl) {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000050);
            eventGeneric.setBoolean(0, bl);
            this.send(eventGeneric);
            this.baiduCarLifeAudible = bl;
        }
    }

    void sendEntContextNotAudible() throws GenericEventException {
        this.sendAndroidAutoAudible(false);
        this.sendCarPlayAudible(false);
        this.sendMirrorLinkAudible(false);
        this.sendMediaAudible(false);
        this.sendBaiduCarLifeAudible(false);
        this.sendRadioAudible(false);
    }

    boolean checkForSentBackAndExecuteIfIndicated(int n) throws GenericEventException {
        boolean bl = false;
        EventGeneric eventGeneric = (EventGeneric)pendingConnectionMap.get(n);
        if (eventGeneric != null && (!this.getBooleanSafe(eventGeneric, 2) || this.getBooleanSafe(eventGeneric, 2) && eventGeneric.getResult() == 12)) {
            eventGeneric.setResult(0);
            eventGeneric.setBlocked(false);
            this.sendBack(eventGeneric);
            bl = true;
            if (ServiceManager.logger2.isTraceEnabled(4)) {
                ServiceManager.logger2.trace(4).append("startConnection: sending back! ").append((Object)eventGeneric).log();
            }
            connectionsOnStackMap.put(n, null);
            pendingConnectionMap.put(n, null);
        } else if (ServiceManager.logger2.isTraceEnabled(4)) {
            ServiceManager.logger2.trace(4).append("startConnection: not sending back! ").append((Object)eventGeneric).log();
        }
        return bl;
    }

    void releaseMuteHfpDownlink() {
        EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent();
        eventGeneric.setInt(0, 106);
        this.triggerObserver(4000004, eventGeneric);
        widebandTriggerOngoing = false;
    }

    void checkUnrequestedAnnouncementAndSendIfIndicated(int n) {
        EventGeneric eventGeneric = (EventGeneric)pendingConnectionMap.get(n);
        if (eventGeneric == null && SoundUtil.isUnrequestedStartAnnouncementRetriggerCandidate(n)) {
            if (ServiceManager.logger2.isTraceEnabled(4)) {
                ServiceManager.logger2.trace(4).append("startConnection: send: UnrequestedAnnouncement!!!: ").append(n).log();
            }
            EventGeneric eventGeneric2 = ServiceManager.mGenericEventFactory.newEvent();
            eventGeneric2.setInt(0, n);
            this.target.triggerObserver(4000031, eventGeneric2);
        }
    }

    boolean handlePauseConnection(int n, AbstractHsmState abstractHsmState) throws GenericEventException, Exception {
        EventGeneric eventGeneric;
        pendingFadeToConnections.remove(n);
        if (n == suspendedFadeToConnection) {
            suspendedFadeToConnection = -1;
        }
        if ((eventGeneric = (EventGeneric)pendingConnectionMap.get(n)) != null && this.getBooleanSafe(eventGeneric, 2)) {
            eventGeneric.setResult(0);
            eventGeneric.setBlocked(false);
            this.sendBack(eventGeneric);
            pendingConnectionMap.put(n, null);
            connectionsOnStackMap.put(n, null);
            if (ServiceManager.logger2.isTraceEnabled(4)) {
                ServiceManager.logger2.trace(4).append("pauseConnection: Sending back because answer on pause is set.").log();
            }
        }
        if (SoundUtil.isEntSource(n)) {
            this.sendEntContextNotAudible();
        }
        this.handledAnsweredEntConn(n, false);
        this.setWidebandSpeech(n);
        this.setPendingResponseOnLoweringConnection(n, false);
        return !SoundUtil.isEntSource(n);
    }

    boolean preventFadeTo(int n) throws GenericEventException {
        boolean bl = false;
        EventGeneric eventGeneric = (EventGeneric)pendingConnectionMap.get(n);
        if (eventGeneric != null) {
            bl = this.getBooleanSafe(eventGeneric, 1);
        }
        return bl;
    }

    void doFadeToConnection(int n) {
        if ((isPowerstateOnTelOrStandby || requestMuteStandbyProcessing) && SoundUtil.isEntSource(n)) {
            if (this.isTraceEnabled()) {
                this.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] ###### PowerstateOnTelOrStandby: ").append(isPowerstateOnTelOrStandby).append(", requestMuteStandbyProcessing: ").append(requestMuteStandbyProcessing).append(", suspend fadeTo for connection ").append(n).log();
            }
            suspendedFadeToConnection = n;
        } else {
            this.target.dsiAudioManagement.fadeToConnection(n, 1);
        }
    }

    void checkRequestMuteStandbyProcessingDoneAndFadeToSuspended(int n) {
        if (n == 3) {
            requestMuteStandbyProcessing = false;
            this.fadeToSuspendedConnections();
        }
    }

    void fadeToSuspendedConnections() {
        if (!isPowerstateOnTelOrStandby && !requestMuteStandbyProcessing && suspendedFadeToConnection != -1) {
            if (this.isTraceEnabled()) {
                this.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] catch up fadeTo for suspended connection ").append(suspendedFadeToConnection).log();
            }
            this.doFadeToConnection(suspendedFadeToConnection);
            suspendedFadeToConnection = -1;
        }
    }

    void setVolumelock(int n, boolean bl) {
        if (this.isTraceEnabled()) {
            this.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] setVolumelock: con: ").append(n).append(", locked: ").append(bl).log();
        }
        this.target.dsiAudioManagement.setVolumelock(n, 1, bl);
    }

    void checkVolumeLockedEntertainmentUnderNonVolumeFocusConnection(int n) {
        if (n == 8 && volumeLockedConnectionsAll.contains(currentEntConnection) && !volumeLockedConnectionsExplicitASL.contains(currentEntConnection)) {
            this.trace("[HsmSoundConnectionHandling.ConnectionHandling] unlock implicit VolumeLock entertainment under non volumeFocus connection");
            this.setVolumelock(currentEntConnection, false);
        }
    }

    void setPendingResponseOnLoweringConnection(int n, boolean bl) {
        if (SoundUtil.isConnectionMayLeadToEntVolZero(n)) {
            pendingResponseOnLoweringConnection = bl ? n : -1;
        }
    }

    void unlockImplicitVolumelock(int n) {
        if (volumeLockedConnectionsAll.contains(n) && !volumeLockedConnectionsExplicitASL.contains(n)) {
            this.setVolumelock(n, false);
            this.warn().append("[HsmSoundConnectionHandling] releasing implicit volumelock detected on end of connection ").append(n).log();
        }
    }

    void requestConnection(int n) {
        if (this.isTraceEnabled()) {
            this.trace().append("[HsmSoundConnectionHandling] requestConnection: ").append(n).append(", standby:").append(standby).log();
        }
        this.dsiAudioManagement.requestConnection(n, 1, 0);
        if (SoundUtil.isEntSource(n)) {
            lastRequestedEntCon = n;
            this.stopTimer(100002);
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(this.target.getTargetId(), this.target.getTargetId(), 100002);
            ((Object)((Object)this.target)).getClass();
            eventGeneric.setInt(0, n);
            TimerServer timerServer = ServiceManager.eventMain.getTimerServer();
            ((Object)((Object)this.target)).getClass();
            timerServer.sendTimedEvent(eventGeneric, 20000L, false, false);
        }
    }

    void sendUserMuteActive(boolean bl, boolean bl2) throws GenericEventException {
        if (this.isTraceEnabled()) {
            this.trace().append("[HsmSoundConnectionHandling] Send ASL_SOUND_USERMUTE_IS_ACTIVE, started: ").append(bl).append(", active: ").append(bl2).log();
        }
        if (this.userMuteStarted != bl || this.userMuteActive != bl2) {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000007);
            eventGeneric.setBoolean(0, bl);
            eventGeneric.setBoolean(1, bl2);
            this.send(eventGeneric);
        }
    }

    void applySystemSoundAudibleStatus() {
        this.target.trace("[HsmSoundConnectionHandling] apply SYSTEM_ENABLE_SOUND_STATUS");
        if (systemSoundAudible) {
            this.releaseConnection(3);
        } else {
            this.requestConnection(3);
            requestMuteStandbyProcessing = true;
        }
    }

    void releaseConnection(int n) {
        if (this.isTraceEnabled()) {
            this.trace().append("[HsmSoundConnectionHandling] releaseConnection: ").append(n).log();
        }
        this.dsiAudioManagement.releaseConnection(n, 1);
    }

    boolean getBooleanSafe(EventGeneric eventGeneric, int n) throws GenericEventException {
        return eventGeneric.getParamType(n) == 0 ? false : eventGeneric.getBoolean(n);
    }

    public HsmSoundConnectionHandling(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
        this.EV_SOUND_SEND_DELAYED_RESTORE_IF_APPLICABLE = 100001;
        this.EV_SOUND_MISSING_ANSWER_REQUEST_ENT_CONN_P0_CONNECTION_INT = 0;
        this.SOUND_MISSING_ANSWER_REQUEST_ENT_CONN_TIMER = 20000;
        this.EV_SOUND_SET_MUTE_VALETPARKING = 100003;
        this.EV_SOUND_SET_MUTE_VALETPARKING_P0_BOOLEAN = 0;
        this.stateInit = new StateSoundConnectionHandlingInit(this, this.hsm, "SoundConnectionHandlingInit", this.getWorkStateParent());
        this.stateConnectionHandling = new StateSoundConnectionHandlingConnectionHandling(this, this.hsm, "ConnectionHandling", this.stateInit);
        this.target = this;
        this.redirectMuteToMedia = false;
    }

    protected HsmState getDefaultState() {
        return this.stateInit;
    }

    public int getDefaultTargetId() {
        return 1390000;
    }

    static Class class$(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new NoClassDefFoundError().initCause(classNotFoundException);
        }
    }

    static {
        setWidebandEvent = null;
        currentValetparkingMuteActive = false;
        pendingEntConnection = -1;
        lastRequestedEntCon = -1;
        isPowerstateOnTelOrStandby = false;
        requestMuteStandbyProcessing = false;
        suspendedFadeToConnection = -1;
    }

    static class 1 {
    }

    private class ValetParkingListenerAudio
    extends ValetParkingListenerAdapter {
        private final HsmSoundConnectionHandling this$0;

        private ValetParkingListenerAudio(HsmSoundConnectionHandling hsmSoundConnectionHandling) {
            this.this$0 = hsmSoundConnectionHandling;
        }

        public void notifyValetParkingStateChanged(boolean bl, ValetParkingCallback valetParkingCallback) {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.target.trace().append("[HsmSoundConnectionHandling] received valetparking mode on: ").append(bl).log();
            }
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(this.this$0.target.getTargetId(), this.this$0.target.getTargetId(), 100003);
            ((Object)((Object)this.this$0.target)).getClass();
            eventGeneric.setBoolean(0, bl);
            this.this$0.sendSafe(eventGeneric);
            if (valetParkingCallback != null) {
                valetParkingCallback.notifyValetParkingTransitionFinished(true);
            }
        }

        ValetParkingListenerAudio(HsmSoundConnectionHandling hsmSoundConnectionHandling, 1 var2_2) {
            this(hsmSoundConnectionHandling);
        }
    }

    public class StateSoundConnectionHandlingInit
    extends AbstractHsmState {
        boolean amready;
        HsmState lastStateAvailable;
        BundleContext bundleContext;
        private Services aslServices;
        private final HsmSoundConnectionHandling this$0;

        public StateSoundConnectionHandlingInit(HsmSoundConnectionHandling hsmSoundConnectionHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundConnectionHandling;
            super(hsm, string, hsmState);
            this.amready = false;
            this.lastStateAvailable = null;
            this.bundleContext = null;
        }

        protected void init() {
            this.this$0.target.initDSI();
            this.this$0.target.dsiAudioManagement.setNotification(new int[]{1, 2, 3}, this.this$0.target.dsiAudioManagementListener);
            this.this$0.target.dsiSound.setNotification(new int[]{14, 24}, this.this$0.target.dsiSoundListener);
            this.this$0.target.dsiSound.setNotification(new int[]{2, 4, 9, 21, 12, 13, 17, 20, 32, 33, 27}, this.this$0.target.dsiSoundListener);
            this.this$0.dsiPowerManagement.setNotification(1, (DSIListener)this.this$0.dsiPowerManagementListener);
            new SoundHAServicesAdapterImpl();
            this.aslServices = ASLFrameworkFactory.getASLFrameworkAPI().getServices();
            this.bundleContext = this.aslServices.getBundleContext();
            ServiceTracker serviceTracker = new ServiceTracker(this.bundleContext, (class$de$vw$mib$asl$api$speechengine$PromptEngine == null ? (class$de$vw$mib$asl$api$speechengine$PromptEngine = HsmSoundConnectionHandling.class$("de.vw.mib.asl.api.speechengine.PromptEngine")) : class$de$vw$mib$asl$api$speechengine$PromptEngine).getName(), new ServiceTrackerCustomizer(this){
                private final StateSoundConnectionHandlingInit this$1;
                {
                    this.this$1 = stateSoundConnectionHandlingInit;
                }

                public Object addingService(ServiceReference serviceReference) {
                    PromptEngine promptEngine = (PromptEngine)this.this$1.bundleContext.getService(serviceReference);
                    ServiceManager.eventDispatcher.createAndSubmitHMIEvent(1810002);
                    return promptEngine;
                }

                public void modifiedService(ServiceReference serviceReference, Object object) {
                }

                public void removedService(ServiceReference serviceReference, Object object) {
                }
            });
            serviceTracker.open();
            this.this$0.valetParkingListener = new ValetParkingListenerAudio(this.this$0, null);
            this.this$0.valetParkingListener.notifyValetParkingStateChanged(ASLSystemFactory.getSystemApi().getValetParkingService().getCurrentValetParkingState(), null);
            ASLSystemFactory.getSystemApi().getValetParkingService().addListener(this.this$0.valetParkingListener);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 2: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.Top] entered HSM_ENTRY");
                    this.init();
                    break;
                }
                case 4: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.Top] entered HSM_EXIT");
                    break;
                }
                case 3: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.Top] entered HSM_START");
                    break;
                }
                case 4000028: {
                    this.this$0.redirectMuteToMedia = true;
                    break;
                }
                case 100001: {
                    if (!this.amready) break;
                    EventGeneric eventGeneric2 = ServiceManager.mGenericEventFactory.newEvent();
                    eventGeneric2.setInt(0, 2);
                    this.this$0.target.triggerObserver(4000021, eventGeneric2);
                    SoundHASUpdater.setcontextAvailable(true);
                    ServiceManager.logger.normal(16).append(" Audio broadcast ASL_SOUND_AUDIOMNGMNT_STATUS: Available restore connections").log();
                    break;
                }
                case 4000002: {
                    int n = eventGeneric.getInt(0);
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.target.trace().append("[HsmSoundConnectionHandling.Top] entered ASL_SOUND_SET_CONNECTION ").append(n).log();
                    }
                    if (this.amready) break;
                    if (SoundUtil.isEntSource(n)) {
                        this.this$0.target.info().append("[HsmSoundConnectionHandling.Top] buffering entertainment connection ").append(n).log();
                        eventGeneric.setBlocked(true);
                        pendingSetEntertainmentConnectionEvent = eventGeneric;
                        break;
                    }
                    this.this$0.warn().append("[HsmSoundConnectionHandling.Top] AMUnavialable! Drop request to non entertainment connection ").append(n).log();
                    eventGeneric.setResult(11);
                    break;
                }
                case 4300037: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.Top] entered ASLSystem.ENABLE_SOUND_STATUS");
                    systemSoundAudible = eventGeneric.getBoolean(0);
                    break;
                }
                case 4000037: {
                    widebandOn = eventGeneric.getBoolean(0);
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("[HsmSoundConnectionHandling.Top] received SET_WIDEBANDSPEECH ").append(widebandOn).log();
                    }
                    this.this$0.dsiSound.setWidebandSpeech(1, widebandOn);
                    break;
                }
                case 100003: {
                    boolean bl = eventGeneric.getBoolean(0);
                    this.handleSetValetparkingMuteState(bl);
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
                ServiceManager.logger.info(16).append(" Audio received AMAvailable: available").log();
                if (!this.this$0.target.getHsm().isActive(this.this$0.stateConnectionHandling)) {
                    this.trans(this.this$0.stateConnectionHandling);
                }
                if (!this.amready) {
                    if (initialStartup) {
                        EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent();
                        eventGeneric.setInt(0, 1);
                        this.this$0.target.triggerObserver(4000021, eventGeneric);
                        SoundHASUpdater.setcontextAvailable(true);
                        ServiceManager.logger.info(16).append(" Audio broadcast ASL_SOUND_AUDIOMNGMNT_STATUS: Available").log();
                    } else {
                        this.this$0.stopTimer(100001);
                        this.this$0.startTimer(100001, 400L, false);
                    }
                }
                this.amready = true;
            } else {
                ServiceManager.logger.info(16).append(" Audio received AMAvailable: unavailable/initializing").log();
                if (!this.this$0.target.getHsm().getState().equals(this.this$0.stateInit)) {
                    this.trans(this.this$0.stateInit);
                }
                if (!initialStartup && this.amready) {
                    EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent();
                    eventGeneric.setInt(0, 0);
                    this.this$0.target.triggerObserver(4000021, eventGeneric);
                    ServiceManager.logger.info(16).append(" Audio broadcast ASL_SOUND_AUDIOMNGMNT_STATUS: UNAvailable");
                    SoundHASUpdater.setcontextAvailable(false);
                }
                this.this$0.clearPendingMapsAndConnections();
                this.amready = false;
            }
        }

        public void dsiAudioManagementAsyncException(int n, String string, int n2) {
            this.this$0.trace("[error]ASYNC:ErrorCode[" + n + "] Text:'" + string + "' RequestId[" + n2 + "]");
        }

        public void dsiSoundAsyncException(int n, String string, int n2) {
            this.this$0.trace("[error]ASYNC:ErrorCode[" + n + "] Text:'" + string + "' RequestId[" + n2 + "]");
            switch (n2) {
                case 1081: {
                    this.this$0.warn().append("[HsmSoundConnectionHandling.Top] asyncException in setWidebandSpeech, cleaning up MuteHfpDownlink!").log();
                    this.this$0.releaseMuteHfpDownlink();
                    break;
                }
            }
        }

        public void dsiSoundUpdateMutePinState(boolean bl, int n) throws GenericEventException {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.Top] received mutePinState: ").append(bl).log();
            }
            currentMutePinState = bl;
            if (!bl && startedSoundControlledConnections.contains(210)) {
                startedSoundControlledConnections.remove(210);
            }
        }

        public void dsiSoundUpdateMuteTheftProtection(boolean bl, int n) throws GenericEventException {
            if (this.this$0.target.isTraceEnabled()) {
                this.this$0.target.trace().append("[HsmSoundConnectionHandling.Top] received updateMuteTheftProtection: ").append(bl).log();
            }
            currentTheftProtectionActive = bl;
            if (!bl && startedMuteSymbolConnections.containsKey(6)) {
                startedMuteSymbolConnections.remove(6);
            }
        }

        public void dsiPowerManagementUpdatePowerManagementState(int n, int n2, int n3) {
            if (this.this$0.target.isTraceEnabled()) {
                this.this$0.target.trace().append("[HsmSoundConnectionHandling.Top] received UpdatePowerManagementState: ").append(n).log();
            }
            boolean bl = isPowerstateOnTelOrStandby = n == 7 || n == 2;
            if (!isPowerstateOnTelOrStandby) {
                this.this$0.fadeToSuspendedConnections();
            }
        }

        private void handleSetValetparkingMuteState(boolean bl) {
            currentValetparkingMuteActive = bl;
            if (this.this$0.target.isTraceEnabled()) {
                this.this$0.target.trace().append("[HsmSoundConnectionHandling.Top] while AMUnavailable recieved valetparking mode: ").append(bl).log();
            }
            if (!bl && startedSoundControlledConnections.contains(205)) {
                startedSoundControlledConnections.remove(205);
            }
        }
    }

    public class StateSoundConnectionHandlingConnectionHandling
    extends AbstractHsmState {
        private short lastVolume;
        private boolean isEntVolZero;
        private boolean isAudioFeedbackActive;
        private IntObjectOptHashMap pendingImplicitFadedInConnections;
        private final HsmSoundConnectionHandling this$0;

        public StateSoundConnectionHandlingConnectionHandling(HsmSoundConnectionHandling hsmSoundConnectionHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundConnectionHandling;
            super(hsm, string, hsmState);
            this.lastVolume = (short)-1;
            this.isEntVolZero = false;
            this.isAudioFeedbackActive = false;
            this.pendingImplicitFadedInConnections = new IntObjectOptHashMap();
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 2: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entered HSM_ENTRY");
                    this.this$0.target.dsiSound.setNotification(36, this.this$0.target.dsiSoundListener);
                    this.handleConnectionHandlingEntry();
                    break;
                }
                case 3: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entered HSM_START");
                    break;
                }
                case 4: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entered HSM_EXIT");
                    break;
                }
                case 4300037: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entered ASLSystem.ENABLE_SOUND_STATUS");
                    systemSoundAudible = eventGeneric.getBoolean(0);
                    this.this$0.applySystemSoundAudibleStatus();
                    break;
                }
                case 1073743083: {
                    int n = eventGeneric.getInt(0);
                    this.isAudioFeedbackActive = n != 0;
                    break;
                }
                case 1073743098: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entered ASL_SOUND_PIN_MUTE");
                    if (startedMuteSymbolConnections.containsKey(8)) {
                        this.handleDeMute();
                        break;
                    }
                    this.handleMute();
                    break;
                }
                case 4000004: {
                    this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entered ASL_SOUND_RELEASE_CONNECTION");
                    int n = eventGeneric.getInt(0);
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] ASL_SOUND_RELEASE_CONNECTION:").append(n).log();
                    }
                    if (!SoundUtil.isEntSource(n)) {
                        if (!lockedConnections.contains(n)) {
                            this.this$0.releaseConnection(n);
                            eventGeneric.setBlocked(true);
                            eventGeneric.setResult(12);
                            pendingReleaseConnectionMap.put(n, (Object)eventGeneric);
                            break;
                        }
                        if (this.this$0.isTraceEnabled()) {
                            this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] connection is locked, release request dropped.").log();
                        }
                        eventGeneric.setResult(11);
                        break;
                    }
                    this.this$0.warn("Release connection called for an entertainment connection. Sender: ", eventGeneric.getSenderTargetId());
                    break;
                }
                case 4000002: {
                    this.handleSetConnection(eventGeneric);
                    break;
                }
                case 4000003: {
                    int n = eventGeneric.getInt(0);
                    this.pendingImplicitFadedInConnections.remove(n);
                    if (pendingFadeToConnections.contains(n)) {
                        this.this$0.doFadeToConnection(n);
                        this.pendingImplicitFadedInConnections.put(n, (Object)eventGeneric);
                        eventGeneric.setBlocked(true);
                        break;
                    }
                    if (lastFadedInConnection == n) {
                        eventGeneric.setResult(0);
                        if (!ServiceManager.logger2.isTraceEnabled(4)) break;
                        ServiceManager.logger2.trace(4).append("ASL_SOUND_FADE_TO_CONNECTION: fadeTo ").append(n).append(" already fadedIn!").log();
                        break;
                    }
                    eventGeneric.setResult(11);
                    if (!ServiceManager.logger2.isTraceEnabled(4)) break;
                    ServiceManager.logger2.trace(4).append("ASL_SOUND_FADE_TO_CONNECTION: fadeTo ").append(n).append(" not requested for started connection!").append((Object)pendingFadeToConnections).log();
                    break;
                }
                case 4000011: {
                    int n = eventGeneric.getInt(0);
                    this.this$0.setVolumelock(n, true);
                    volumeLockedConnectionsExplicitASL.add(n);
                    break;
                }
                case 4000012: {
                    int n = eventGeneric.getInt(0);
                    if (n == 9) {
                        this.this$0.info("[HsmSoundConnectionHandling.ConnectionHandling] VolumeLock on EntertainmentSuppression must not be released! Request is denied!");
                        eventGeneric.setResult(11);
                        break;
                    }
                    releaseVolumelockRunningOnConnection = n;
                    this.this$0.setVolumelock(n, false);
                    volumeLockedConnectionsExplicitASL.remove(n);
                    break;
                }
                case 0x400004FF: {
                    if (!this.this$0.isTraceEnabled()) break;
                    this.this$0.trace().append("[SoundSetterHandling] recieved ASL_SOUND_SET_VOLUME_LOCK.").log();
                    break;
                }
                case 0x40000500: {
                    if (!this.this$0.isTraceEnabled()) break;
                    this.this$0.trace().append("[SoundSetterHandling] recieved ASL_SOUND_RESET_VOLUME_LOCK.").log();
                    break;
                }
                case 4000013: {
                    int n = eventGeneric.getInt(0);
                    boolean bl = eventGeneric.getBoolean(1);
                    if (bl) {
                        lockedConnections.add(n);
                        if (!this.this$0.isTraceEnabled()) break;
                        this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] locked connection: ").append(n).log();
                        break;
                    }
                    boolean bl2 = lockedConnections.contains(n);
                    lockedConnections.remove(n);
                    if (!this.this$0.isTraceEnabled() || !bl2) break;
                    this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] unlock connection: ").append(n).log();
                    break;
                }
                case 4300062: {
                    this.initFromPersistence(false);
                    break;
                }
                case 4000021: {
                    int n = eventGeneric.getInt(0);
                    if (n != 2) break;
                    this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entered ASL_SOUND_AUDIOMNGMNT_STATUS: AVAILABLE_RESTORE_CONNECTIONS");
                    this.restoreConnections();
                    break;
                }
                case 100002: {
                    int n = eventGeneric.getInt(0);
                    this.this$0.handledAnsweredEntConn(n, true);
                    EventGeneric eventGeneric2 = (EventGeneric)pendingConnectionMap.get(n);
                    if (eventGeneric2 == null) break;
                    ServiceManager.logger2.warn(4).append("Giving up waiting for response to requestConnection ").append(n).append(" , sending answer.").log();
                    eventGeneric2.setResult(11);
                    eventGeneric2.setBlocked(false);
                    this.this$0.getEventDispatcher().sendBack(eventGeneric2);
                    pendingConnectionMap.put(n, null);
                    break;
                }
                case 4000034: 
                case 4000046: {
                    this.handleMute();
                    break;
                }
                case 4000035: 
                case 4000047: {
                    this.handleDeMute();
                    break;
                }
                case 4000037: {
                    setWidebandEvent = eventGeneric;
                    widebandOn = eventGeneric.getBoolean(0);
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] received SET_WIDEBANDSPEECH ").append(widebandOn).log();
                    }
                    if (!SoundUtil.isHigh()) {
                        this.this$0.trace("WidebandSpeech mode switch required on High systems only");
                        break;
                    }
                    if (!widebandTriggerOngoing) {
                        widebandTriggerOngoing = true;
                        this.handleSetWidebandspeech();
                        break;
                    }
                    this.this$0.info("Received setWidebandspeech during ongoing sequence");
                    break;
                }
                case 4000042: {
                    boolean bl = eventGeneric.getBoolean(0);
                    this.handleSetMicMuteState(bl);
                    break;
                }
                case 100003: {
                    boolean bl = eventGeneric.getBoolean(0);
                    this.handleSetValetparkingMuteState(bl);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiAudioManagementStartConnection(int n, int n2) throws GenericEventException {
            this.this$0.handleStartConnection(n);
        }

        public void dsiAudioManagementPauseConnection(int n, int n2) throws Exception {
            if (ServiceManager.logger2.isTraceEnabled(4)) {
                ServiceManager.logger2.trace(4).append("pauseConnection: ").append(n).log();
            }
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSIAUDIOMANAGEMENT_PAUSECONNECTION: ").append(n).log();
            }
            this.this$0.handlePauseConnection(n, this);
        }

        public void dsiAudioManagementStopConnection(int n, int n2) throws Exception {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSIAUDIOMANAGEMENT_STOPCONNECTION: ").append(n).log();
            }
            if (ServiceManager.logger2.isTraceEnabled(4)) {
                ServiceManager.logger2.trace(4).append("stopConnection: ").append(n).log();
            }
            pendingFadeToConnections.remove(n);
            if (n == suspendedFadeToConnection) {
                suspendedFadeToConnection = -1;
            }
            this.this$0.checkRequestMuteStandbyProcessingDoneAndFadeToSuspended(n);
            this.this$0.setPendingResponseOnLoweringConnection(n, false);
            this.this$0.unlockImplicitVolumelock(n);
            if (n == 8) {
                this.this$0.sendUserMuteActive(false, this.this$0.userMuteActive);
                this.this$0.userMuteStarted = false;
            }
            this.this$0.handleStopMuteSymbolConnections(n);
            this.this$0.handleStopSoundControlledConnections(n);
            this.sendBackPendingReleaseConnectionEvent(n, 0);
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000015);
            eventGeneric.setInt(0, n);
            this.this$0.send(eventGeneric);
            if (connectionsOnStackMap.containsKey(n)) {
                if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("stopConnection: found entry for ").append(n).append(" in connectionsOnStackMap, not sending answer.").log();
                }
                connectionsOnStackMap.remove(n);
            } else {
                EventGeneric eventGeneric2 = (EventGeneric)pendingConnectionMap.get(n);
                if (eventGeneric2 != null && !SoundUtil.isMediaSource(n) && !SoundUtil.isRadioSource(n) && n != 9) {
                    if (this.this$0.isTraceEnabled()) {
                        this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] Connection ").append(n).append(" is stopped without ever been faded in (FCT-Con which is not fadedIn, or due to higher priority connection in foreground)").log();
                    }
                    if (ServiceManager.logger2.isTraceEnabled(4)) {
                        ServiceManager.logger2.trace(4).append("stopConnection: found entry for ").append(n).append(" in pendingConnectionMap, sending answer.").log();
                    }
                    eventGeneric2.setResult(11);
                    eventGeneric2.setBlocked(false);
                    this.this$0.getEventDispatcher().sendBack(eventGeneric2);
                    pendingConnectionMap.put(n, null);
                }
            }
        }

        public void dsiAudioManagementErrorConnection(int n, int n2, int n3) throws GenericEventException {
            this.this$0.warn().append("AM: errorconnection (conn: ").append(n).append(", error: ").append(n3).append(", terminal: ").append(n2).append(")").log();
            this.this$0.handledAnsweredEntConn(n, false);
            this.this$0.setWidebandSpeech(n);
            this.this$0.checkRequestMuteStandbyProcessingDoneAndFadeToSuspended(n);
            this.this$0.setPendingResponseOnLoweringConnection(n, false);
            this.sendBackPendingFadeToEvent(n, 11);
            this.sendBackPendingReleaseConnectionEvent(n, 11);
            this.this$0.unlockImplicitVolumelock(n);
            volumeLockedConnectionsAll.remove(n);
        }

        public void dsiAudioManagementFadedIn(int n, int n2) throws GenericEventException {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSIAUDIOMANAGEMENT_FADEDIN: ").append(n).log();
            }
            lastFadedInConnection = n;
            EventGeneric eventGeneric = (EventGeneric)pendingConnectionMap.get(n);
            if (eventGeneric != null) {
                if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("fadedIn: sending back! ").append((Object)eventGeneric).log();
                }
                eventGeneric.setResult(0);
                eventGeneric.setBlocked(false);
                this.this$0.getEventDispatcher().sendBack(eventGeneric);
                pendingConnectionMap.put(n, null);
            } else if (ServiceManager.logger2.isTraceEnabled(4)) {
                ServiceManager.logger2.trace(4).append("fadedIn: not sending back! ").append((Object)eventGeneric).log();
            }
            if (SoundUtil.isEntSource(n)) {
                this.this$0.sendMediaAudible(SoundUtil.isMediaSource(n) || n == 9);
                this.this$0.sendRadioAudible(SoundUtil.isRadioEntertainmentSource(n));
                this.this$0.sendMirrorLinkAudible(SoundUtil.isMirrorlinkEntertainmentSource(n));
                this.this$0.sendCarPlayAudible(SoundUtil.isCarPlayEntertainmentSource(n));
                this.this$0.sendAndroidAutoAudible(SoundUtil.isAndroidAutoEntertainmentSource(n));
                this.this$0.sendBaiduCarLifeAudible(SoundUtil.isBaiduEntertainmentSource(n));
            }
            this.this$0.handledAnsweredEntConn(n, false);
            if (!volumeLockedConnectionsExplicitASL.contains(n)) {
                this.this$0.setVolumelock(n, false);
            } else if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] connection is VolumeLocked, no implicit VolUnlock done.").log();
            }
            this.sendBackPendingFadeToEvent(n, 0);
        }

        public void dsiAudioManagementResponseVolumelock(int n, int n2, boolean bl) {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSIAUDIOMANAGEMENT_RESPONSEVOLUMELOCK (conn: ").append(n).append(", locked: ").append(bl).append(", terminal: ").append(n2).append(")").log();
            }
            if (bl) {
                volumeLockedConnectionsAll.add(n);
                if ((this.this$0.userMuteActive || this.this$0.userMuteStarted) && SoundUtil.isEntSource(n) && !volumeLockedConnectionsExplicitASL.contains(n)) {
                    this.this$0.trace("[HsmSoundConnectionHandling.ConnectionHandling] detected implicit entertainment volumelock below mute, unlocking");
                    this.this$0.setVolumelock(n, false);
                }
            } else {
                if (releaseVolumelockRunningOnConnection == n) {
                    releaseVolumelockRunningOnConnection = -1;
                }
                volumeLockedConnectionsAll.remove(n);
            }
        }

        public void dsiSoundResponseWidebandSpeech(int n, boolean bl) throws GenericEventException {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSISound responseWidebandSpeech received, wideband on: ").append(bl).append(", widebandTriggerOngoing: ").append(widebandTriggerOngoing).append(", widebandOn:").append(widebandOn).append(", setWBEvent:").append(setWidebandEvent != null).log();
            }
            if (setWidebandEvent != null) {
                this.this$0.setWidebandSpeech(106);
            } else {
                widebandTriggerOngoing = false;
                this.this$0.releaseMuteHfpDownlink();
            }
        }

        public void dsiAudioManagementUpdateActiveConnection(int n, int n2, int n3) throws GenericEventException {
            standby = n == 3;
            int n4 = SoundUtil.getActiveAudioComponentASL(n);
            if (SoundUtil.getActiveAudioComponentASL(currentConnection) != n4) {
                if (this.this$0.isTraceEnabled()) {
                    this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] send ActiveAudioComponent: ").append(n4).log();
                }
                EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000040);
                eventGeneric.setInt(0, n4);
                this.this$0.send(eventGeneric);
            }
            this.this$0.sendUserMuteActive(this.this$0.userMuteStarted, n == 8);
            this.this$0.userMuteActive = n == 8;
            currentConnection = n;
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSIAUDIOMANAGEMENT_UPDATEACTIVECONNECTION: ").append(currentConnection).append(", standby: ").append(standby).log();
            }
            ServiceManager.logger.normal(16).append(" Audio foreground: ").append(n).log();
        }

        public void dsiAudioManagementUpdateActiveEntertainmentConnection(int n, int n2, int n3) throws Exception {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] DSIAUDIOMANAGEMENT_UPDATEACTIVEENTERTAINMENTCONNECTION: ").append(n).log();
            }
            ServiceManager.logger.normal(16).append(" Audio entertainment: ").append(n).log();
            if (n != 0) {
                EventGeneric eventGeneric;
                if (SoundUtil.isRadioSource(currentEntConnection) && SoundUtil.isMediaSource(n) || SoundUtil.isRadioSource(previousEntConnection) && currentEntConnection == 9 && SoundUtil.isMediaSource(n)) {
                    eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000009);
                    this.this$0.send(eventGeneric);
                }
                if ((currentEntConnection = n) != (previousEntConnection = currentEntConnection)) {
                    eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000049);
                    eventGeneric.setInt(0, currentEntConnection);
                    eventGeneric.setInt(1, previousEntConnection);
                    this.this$0.sendSafe(eventGeneric);
                }
            }
        }

        public void dsiSoundUpdateMutePinState(boolean bl, int n) throws GenericEventException {
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling] received mutePinState: ").append(bl).log();
            }
            currentMutePinState = bl;
            this.requestReleaseMutPinConnections(bl);
        }

        public void dsiSoundUpdateMuteTheftProtection(boolean bl, int n) throws GenericEventException {
            if (this.this$0.target.isTraceEnabled()) {
                this.this$0.target.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] updateMuteTheftProtection: ").append(bl).log();
            }
            currentTheftProtectionActive = bl;
            if (bl) {
                this.this$0.requestConnection(6);
            } else {
                this.this$0.releaseConnection(6);
            }
        }

        public void dsiSoundUpdateVolume(int n, int n2, short s, int n3) throws Exception {
            if (this.this$0.target.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling] update volume of connection: ").append(n).append(", volume: ").append((int)s).log();
            }
            if (this.lastVolume != s) {
                if (n == 8 && this.lastVolume == 0) {
                    this.sendEntVolumeZero(false);
                }
                if (s == 0 && pendingResponseOnLoweringConnection != -1 && this.this$0.target.isTraceEnabled()) {
                    this.this$0.trace().append("[HsmSoundConnectionHandling] detected MayLowering2Mute request pending on ").append(pendingResponseOnLoweringConnection).log();
                }
                if (n == currentEntConnection && n != 4 && n != 5 && n != 94 && currentConnection != 5 && currentConnection != 94 && currentConnection != 83 && currentConnection != 117 && currentConnection != 116 && currentConnection != 155 && currentConnection != 161 && currentConnection != 171 && currentConnection != 235 && currentConnection != 242 && pendingResponseOnLoweringConnection == -1) {
                    if (s == 0) {
                        this.sendEntVolumeZero(true);
                        this.requestMute(false);
                    } else if (this.lastVolume == 0) {
                        this.sendEntVolumeZero(false);
                    }
                }
            }
            this.lastVolume = s;
        }

        private void requestMute(boolean bl) throws Exception {
            if (this.this$0.redirectMuteToMedia && !bl) {
                this.this$0.triggerObserver(4000029, null);
            } else {
                this.this$0.requestConnection(8);
                this.this$0.info("not redirecting mute to media");
            }
        }

        private void releaseMute() throws Exception {
            if (this.this$0.redirectMuteToMedia) {
                this.this$0.triggerObserver(4000030, null);
            } else {
                this.this$0.info("not redirecting demute to media");
                this.this$0.releaseConnection(8);
            }
        }

        private void handleConnectionHandlingEntry() throws Exception {
            EventGeneric eventGeneric;
            if (initialStartup) {
                eventGeneric = ServiceManager.mGenericEventFactory.newEvent(this.this$0.getTargetId(), 5603, 5);
                this.this$0.send(eventGeneric);
                initialStartup = false;
            } else {
                this.this$0.applySystemSoundAudibleStatus();
            }
            if (currentTheftProtectionActive && !startedMuteSymbolConnections.containsKey(6)) {
                this.this$0.requestConnection(6);
            }
            this.initFromPersistence(true);
            if (currentMutePinState && !startedSoundControlledConnections.contains(210)) {
                this.requestReleaseMutPinConnections(currentMutePinState);
            }
            if (currentValetparkingMuteActive && !startedSoundControlledConnections.contains(205) || !currentValetparkingMuteActive && startedSoundControlledConnections.contains(205)) {
                this.handleSetValetparkingMuteState(currentValetparkingMuteActive);
            }
            if (pendingSetEntertainmentConnectionEvent != null) {
                if (this.this$0.isTraceEnabled()) {
                    this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] send pending event: ").append((Object)pendingSetEntertainmentConnectionEvent).log();
                }
                this.this$0.getEventDispatcher().send(pendingSetEntertainmentConnectionEvent);
                pendingSetEntertainmentConnectionEvent = null;
            }
            eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000011);
            eventGeneric.setInt(0, 9);
            this.this$0.sendSafe(eventGeneric);
        }

        private void handleSetConnection(EventGeneric eventGeneric) throws Exception {
            int n = eventGeneric.getInt(0);
            if (this.this$0.isTraceEnabled()) {
                this.this$0.trace().append("[HsmSoundConnectionHandling.ConnectionHandling] entered ASL_SOUND_SET_CONNECTION: ").append(n).log();
            }
            eventGeneric.setBlocked(true);
            eventGeneric.setResult(12);
            boolean bl = SoundUtil.isEntSource(n);
            if (bl && pendingEntConnection != -1) {
                if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("Received ASL_SOUND_SET_CONNECTION event: Holding back ").append(n).append(" because another entertainment request is still pending: ").append(pendingEntConnection).log();
                }
                pendingEntConnectionEvent = eventGeneric;
            } else {
                pendingConnectionMap.put(n, (Object)eventGeneric);
                this.this$0.setPendingResponseOnLoweringConnection(n, true);
                this.this$0.requestConnection(n);
            }
            if (bl) {
                if (ServiceManager.logger2.isTraceEnabled(4)) {
                    ServiceManager.logger2.trace(4).append("Received ASL_SOUND_SET_CONNECTION event: setting pending entertainment connection ").append(n).log();
                }
                pendingEntConnection = n;
            }
            if (ServiceManager.logger2.isTraceEnabled(4)) {
                boolean bl2 = this.this$0.getBooleanSafe(eventGeneric, 1);
                boolean bl3 = this.this$0.getBooleanSafe(eventGeneric, 2);
                ServiceManager.logger2.trace(4).append("Received ASL_SOUND_SET_CONNECTION event: ").append(n).append(", prevent: ").append(bl2).append(", response on pause: ").append(bl3).log();
            }
        }

        private void initFromPersistence(boolean bl) throws Exception {
            if (ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().getUserMuteStarted() == 1) {
                this.this$0.trace("[HsmSoundConnectionHandling.ConnectionHandling] Restore MUTE_USER from persistence");
                this.requestMute(bl);
            } else {
                this.this$0.trace("[HsmSoundConnectionHandling.ConnectionHandling] No MUTE_USER in persistence");
            }
        }

        private void restoreConnections() {
            if (startedMuteSymbolConnections.containsKey(6)) {
                this.this$0.requestConnection(6);
            }
            if (startedMuteSymbolConnections.containsKey(8)) {
                this.this$0.requestConnection(8);
            }
            IntIterator intIterator = startedSoundControlledConnections.iterator();
            while (intIterator.hasNext()) {
                int n = intIterator.next();
                this.this$0.requestConnection(n);
            }
            intIterator = ServiceManager.mGenericEventFactory.newEvent(4000011);
            intIterator.setInt(0, 9);
            this.this$0.sendSafe((EventGeneric)intIterator);
        }

        private void requestReleaseMutPinConnections(boolean bl) {
            if (bl) {
                this.this$0.requestConnection(210);
            } else {
                this.this$0.releaseConnection(210);
            }
        }

        private void sendEntVolumeZero(boolean bl) throws GenericEventException {
            if (this.isEntVolZero != bl) {
                if (this.this$0.target.isTraceEnabled()) {
                    this.this$0.target.trace().append("[HsmSoundConnectionHandling] Send ASL_SOUND_ENTERTAINMENT_VOLUME_IS_ZERO: ").append(bl).log();
                }
                EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000014);
                eventGeneric.setBoolean(0, bl);
                this.this$0.send(eventGeneric);
                this.isEntVolZero = bl;
            }
        }

        private void handleMute() throws Exception {
            if (this.isAudioFeedbackActive) {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] sound setup volume slider open: drop (de)mute");
                return;
            }
            this.requestMute(false);
        }

        private void handleDeMute() throws Exception {
            if (this.isAudioFeedbackActive) {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] sound setup volume slider open: drop (de)mute");
                return;
            }
            if (!volumeLockedConnectionsAll.contains(currentEntConnection) || releaseVolumelockRunningOnConnection == currentEntConnection) {
                this.releaseMute();
            } else {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] entertainment is volumelocked: drop demute");
            }
        }

        private void handleSetWidebandspeech() {
            EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent();
            eventGeneric.setInt(0, 106);
            this.this$0.triggerObserver(4000002, eventGeneric);
        }

        private void handleSetMicMuteState(boolean bl) {
            if (ServiceManager.configManagerDiag.getAM_SSEonMMX()) {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] redirect MicMute to SSE");
                EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000041);
                eventGeneric.setBoolean(0, bl);
                this.this$0.sendSafe(eventGeneric);
            } else if (bl) {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] request MicMute connection");
                this.this$0.requestConnection(102);
            } else {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] release MicMute connection");
                this.this$0.releaseConnection(102);
            }
        }

        private void handleSetValetparkingMuteState(boolean bl) {
            currentValetparkingMuteActive = bl;
            if (bl) {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] request valetparking mute connection");
                this.this$0.requestConnection(205);
            } else {
                this.this$0.target.trace("[HsmSoundConnectionHandling.ConnectionHandling] release valetparking mute connection");
                this.this$0.releaseConnection(205);
            }
        }

        private void sendBackPendingFadeToEvent(int n, int n2) throws GenericEventException {
            EventGeneric eventGeneric = (EventGeneric)this.pendingImplicitFadedInConnections.get(n);
            if (eventGeneric != null && n == eventGeneric.getInt(0)) {
                eventGeneric.setResult(n2);
                eventGeneric.setBlocked(false);
                this.this$0.sendBackSafe(eventGeneric);
                this.pendingImplicitFadedInConnections.remove(n);
            }
        }

        private void sendBackPendingReleaseConnectionEvent(int n, int n2) {
            EventGeneric eventGeneric;
            if (pendingReleaseConnectionMap.containsKey(n) && (eventGeneric = (EventGeneric)pendingReleaseConnectionMap.get(n)) != null) {
                if (this.this$0.isTraceEnabled()) {
                    this.this$0.trace().append("[HsmSoundConnectionHandling] sendBackPendingReleaseConnection event for connection ").append(n).log();
                }
                eventGeneric.setResult(n2);
                eventGeneric.setBlocked(false);
                this.this$0.sendBackSafe(eventGeneric);
                pendingReleaseConnectionMap.remove(n);
                if (this.this$0.isTraceEnabled() && !pendingReleaseConnectionMap.isEmpty()) {
                    this.this$0.trace().append("[HsmSoundConnectionHandling] pendingReleaseConnectionMap: ").append((Object)pendingReleaseConnectionMap).log();
                }
            }
        }
    }
}
