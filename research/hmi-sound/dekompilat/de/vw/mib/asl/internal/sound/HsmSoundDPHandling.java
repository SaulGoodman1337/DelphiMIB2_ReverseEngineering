/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.api.navigation.ASLNavigationFactory
 *  de.vw.mib.asl.api.navigation.ASLNavigationServices
 *  de.vw.mib.asl.api.navigation.ASLNavigationServicesListener
 *  de.vw.mib.asl.framework.api.diagnosis.config.Coding
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory
 *  de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory
 *  de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory
 *  de.vw.mib.asl.framework.internal.framework.AbstractASLHsmTarget
 *  de.vw.mib.asl.framework.internal.framework.ServiceManager
 *  de.vw.mib.asl.framework.internal.framework.dsi.util.Utils
 *  de.vw.mib.asl.internal.list.impl.GenericASLList
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEventException
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.Target
 *  de.vw.mib.genericevents.hsm.AbstractHsmState
 *  de.vw.mib.genericevents.hsm.Hsm
 *  de.vw.mib.genericevents.hsm.HsmState
 *  de.vw.mib.log4mib.LogMessage
 *  de.vw.mib.reflection.RuntimeUtil
 *  de.vw.mib.util.Util
 *  generated.de.vw.mib.asl.internal.ListManager
 */
package de.vw.mib.asl.internal.sound;

import de.vw.mib.asl.api.navigation.ASLNavigationFactory;
import de.vw.mib.asl.api.navigation.ASLNavigationServices;
import de.vw.mib.asl.api.navigation.ASLNavigationServicesListener;
import de.vw.mib.asl.framework.api.diagnosis.config.Coding;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory;
import de.vw.mib.asl.framework.api.framework.ASLFrameworkFactory;
import de.vw.mib.asl.framework.api.startupv7r.ASLStartupv7rFactory;
import de.vw.mib.asl.framework.internal.framework.AbstractASLHsmTarget;
import de.vw.mib.asl.framework.internal.framework.ServiceManager;
import de.vw.mib.asl.framework.internal.framework.dsi.util.Utils;
import de.vw.mib.asl.internal.list.impl.GenericASLList;
import de.vw.mib.asl.internal.sound.ASLSoundData;
import de.vw.mib.asl.internal.sound.AbstractASLHsmSoundTarget;
import de.vw.mib.asl.internal.sound.SoundCapabilitiesUpdater;
import de.vw.mib.asl.internal.sound.SoundUtil;
import de.vw.mib.asl.internal.sound.has.SoundHASUpdater;
import de.vw.mib.asl.internal.sound.transformer.SoundEqualizerBandCollector;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEventException;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.Target;
import de.vw.mib.genericevents.hsm.AbstractHsmState;
import de.vw.mib.genericevents.hsm.Hsm;
import de.vw.mib.genericevents.hsm.HsmState;
import de.vw.mib.log4mib.LogMessage;
import de.vw.mib.reflection.RuntimeUtil;
import de.vw.mib.util.Util;
import generated.de.vw.mib.asl.internal.ListManager;
import generated.de.vw.mib.asl.internal.sound.ASLSoundPropertyManager;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundBalanceFaderCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsBalanceLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsBassLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsCantonSurroundLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsFaderLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsGALALimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsMiddleLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsSubwooferLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsTrebleLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeEntertainmentLimitsCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeOnVolumeSetupiLimitCollector;
import org.dsi.ifc.audio.AmplifierCapabilities;
import org.dsi.ifc.audio.DSIAudioManagement;
import org.dsi.ifc.audio.DSIAudioManagementListener;
import org.dsi.ifc.audio.DSISound;
import org.dsi.ifc.audio.DSISoundListener;

public class HsmSoundDPHandling
extends AbstractASLHsmSoundTarget {
    protected DSIAudioManagement dsiAudioManagement;
    protected DSISound dsiSound;
    protected DSIAudioManagementListener dsiAudioManagementListener;
    protected DSISoundListener dsiSoundListener;
    final HsmState stateInit;
    final HsmState stateHandling;
    protected ASLNavigationServicesListener aslNavigationServiceListener;
    protected ASLNavigationServices aslNavigationServices;
    SoundCapabilitiesUpdater soundCapabilities;
    protected final int EV_SOUND_ANSWER_DIAGNOSIS_DATA;
    boolean isInternalAmp;
    boolean isDynAudioAmp;
    protected final int CONNECTION_UNSET;
    int activeEntConnection;
    int activeConnection;
    static Class class$org$dsi$ifc$audio$DSIAudioManagement;
    static Class class$org$dsi$ifc$audio$DSISound;
    static Class class$org$dsi$ifc$audio$DSIAudioManagementListener;
    static Class class$org$dsi$ifc$audio$DSISoundListener;
    static Class class$de$vw$mib$asl$api$sound$capabilities$SoundCapabilitiesService;

    protected void initDSI() {
        DSIProxy dSIProxy = DSIProxyFactory.getDSIProxyAPI().getDSIProxy();
        this.dsiAudioManagement = (DSIAudioManagement)dSIProxy.getService((Target)this, class$org$dsi$ifc$audio$DSIAudioManagement == null ? (class$org$dsi$ifc$audio$DSIAudioManagement = HsmSoundDPHandling.class$("org.dsi.ifc.audio.DSIAudioManagement")) : class$org$dsi$ifc$audio$DSIAudioManagement);
        this.dsiSound = (DSISound)dSIProxy.getService((Target)this, class$org$dsi$ifc$audio$DSISound == null ? (class$org$dsi$ifc$audio$DSISound = HsmSoundDPHandling.class$("org.dsi.ifc.audio.DSISound")) : class$org$dsi$ifc$audio$DSISound);
        this.dsiAudioManagementListener = (DSIAudioManagementListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$audio$DSIAudioManagementListener == null ? (class$org$dsi$ifc$audio$DSIAudioManagementListener = HsmSoundDPHandling.class$("org.dsi.ifc.audio.DSIAudioManagementListener")) : class$org$dsi$ifc$audio$DSIAudioManagementListener);
        this.dsiSoundListener = (DSISoundListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$audio$DSISoundListener == null ? (class$org$dsi$ifc$audio$DSISoundListener = HsmSoundDPHandling.class$("org.dsi.ifc.audio.DSISoundListener")) : class$org$dsi$ifc$audio$DSISoundListener);
        this.soundCapabilities = new SoundCapabilitiesUpdater();
        ASLFrameworkFactory.getASLFrameworkAPI().getServices().getASLComponentRegistry().registerAPI(class$de$vw$mib$asl$api$sound$capabilities$SoundCapabilitiesService == null ? (class$de$vw$mib$asl$api$sound$capabilities$SoundCapabilitiesService = HsmSoundDPHandling.class$("de.vw.mib.asl.api.sound.capabilities.SoundCapabilitiesService")) : class$de$vw$mib$asl$api$sound$capabilities$SoundCapabilitiesService, (Object)this.soundCapabilities);
    }

    public HsmSoundDPHandling(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
        this.stateInit = new StateSoundDPHandlingInit(this, this.hsm, "SoundDPHandlingInit", this.getWorkStateParent());
        this.stateHandling = new StateSoundDPHandlingHandling(this, this.hsm, "SoundDPHandlingHandling", this.stateInit);
        this.aslNavigationServiceListener = new ASLNavigationServicesListener(this){
            private final HsmSoundDPHandling this$0;
            {
                this.this$0 = hsmSoundDPHandling;
            }

            public void updateServiceAvailable(boolean bl) {
                if (this.this$0.isTraceEnabled()) {
                    this.this$0.trace().append("Sound set Navigation items available: ").append(bl).log();
                }
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810041, (boolean)bl);
            }

            public void importContactResult(int n) {
            }

            public void updateContactCapacity(int n) {
            }

            public void updateGuidanceActive(boolean bl) {
            }
        };
        this.aslNavigationServices = ASLNavigationFactory.getNavigationApi().getASLNavigationServices(this.aslNavigationServiceListener);
        this.EV_SOUND_ANSWER_DIAGNOSIS_DATA = 100001;
        this.isInternalAmp = true;
        this.isDynAudioAmp = false;
        this.CONNECTION_UNSET = -1;
        this.activeEntConnection = -1;
        this.activeConnection = -1;
    }

    protected HsmState getDefaultState() {
        return this.stateInit;
    }

    public int getDefaultTargetId() {
        return 1390001;
    }

    boolean checkDynAudio() {
        return !this.isInternalAmp && ServiceManager.configManagerDiag.isFeatureFlagSet(433) && !ServiceManager.configManagerDiag.isFeatureFlagSet(106);
    }

    void checkDynAudioFunctionsAvailable() {
        int n = SoundUtil.getRequiredPresetEQForExtendedAudio();
        int n2 = SoundUtil.getRequiredPresetPositionsForExtendedAudio();
        boolean bl = SoundUtil.isExtendedAudioAvailable(ASLSoundData.amplifierCapabilities, ASLSoundData.presetPositionList, ASLSoundData.presetEQList);
        this.info().append("Sound check extended audio functions. isVW:").append(SoundUtil.isVW()).append(", isSkoda:").append(SoundUtil.isSkoda()).append(", isSeat:").append(SoundUtil.isSeat()).append(", requiredPresetPosition: 0x").append(Integer.toHexString(n2)).append(", availablePresetPositionList: 0x").append(Integer.toHexString(ASLSoundData.presetPositionList)).append(", requiredPresetEQ: 0x").append(Integer.toHexString(n)).append(", availablePresetEQ: 0x").append(Integer.toHexString(ASLSoundData.presetEQList)).append(". => extended audio available: ").append(bl).log();
        HsmSoundDPHandling.writeBooleanToDatapool((int)3629, (boolean)bl);
    }

    void checkIsTMBManEQMainAvailable() {
        boolean bl = SoundUtil.isTMBMainAvailable(ASLSoundData.equalizerFrequencies);
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810030, (boolean)bl);
        boolean bl2 = SoundUtil.isManEQMainAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810031, (boolean)bl2);
    }

    void checkIsBalanceFaderMainAvailable() {
        boolean bl = SoundUtil.isBalanceFaderMainAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810032, (boolean)bl);
        boolean bl2 = SoundUtil.isBalanceMainAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810033, (boolean)bl2);
    }

    void checkIsDynaudioCharacterPresetAvailable() {
        boolean bl = SoundUtil.isDynaudioCharacterPresetAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810016, (boolean)bl);
        this.soundCapabilities.onDynaudioCharacterPresetsAvailableChanged(bl);
    }

    void checkIsDynaudioFocusPresetAvailable() {
        boolean bl = SoundUtil.isDynaudioFocusPresetAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810019, (boolean)bl);
    }

    void checkIsDynaudioSurroundLevelAvailable() {
        boolean bl = false;
        bl = SoundUtil.isVW() && SoundUtil.isAmpDynaudio(ASLSoundData.amplifierCapabilities) && SoundUtil.hasValidSurroundRange();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810017, (boolean)bl);
    }

    void checkIsCantonSoundPresetAvailable() {
        boolean bl = SoundUtil.isCantonSoundPresetAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810022, (boolean)bl);
    }

    void checkIsCantonSoundFocusAvailable() {
        boolean bl = SoundUtil.isCantonSoundFocusAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810020, (boolean)bl);
    }

    void checkIsCantonSurroundAvailable() {
        boolean bl = SoundUtil.isCantonSurroundAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810021, (boolean)bl);
    }

    void checkIsSoundCharactersAvailable() {
        boolean bl = SoundUtil.isSoundCharactersAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810026, (boolean)bl);
    }

    void checkIsSurroundAvailable() {
        boolean bl = SoundUtil.isSurroundAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810027, (boolean)bl);
    }

    void checkIsSeatOrSkodaSoundFocusAvailable() {
        boolean bl = SoundUtil.isSkodaStandardSoundFocusDriverAvailable(ASLSoundData.presetPositionList);
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810046, (bl || SoundUtil.isSeat() ? 1 : 0) != 0);
        boolean bl2 = SoundUtil.isSkodaStandardSoundFocusFrontAvailable(ASLSoundData.presetPositionList);
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810047, (boolean)bl2);
        boolean bl3 = SoundUtil.isSeatSoundFocusAvailable(ASLSoundData.amplifierCapabilities, ASLSoundData.presetPositionList) || SoundUtil.isSkodaStandardSoundFocusAvailable();
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810045, (boolean)bl3);
    }

    void checkIsBeatsFocusPresetAvailable() {
        boolean bl = SoundUtil.isBeatsFocusPresetAvailable(ASLSoundData.amplifierCapabilities, ASLSoundData.presetPositionList);
        HsmSoundDPHandling.writeBooleanToDatapool((int)1810050, (boolean)bl);
    }

    void checkAllBrandAndAmpDependingFunctions() {
        this.checkIsDynaudioCharacterPresetAvailable();
        this.checkIsDynaudioFocusPresetAvailable();
        this.checkIsDynaudioSurroundLevelAvailable();
        this.checkIsCantonSoundPresetAvailable();
        this.checkIsCantonSoundFocusAvailable();
        this.checkIsCantonSurroundAvailable();
        this.checkIsSoundCharactersAvailable();
        this.checkIsSurroundAvailable();
        this.checkIsSeatOrSkodaSoundFocusAvailable();
        this.checkIsBeatsFocusPresetAvailable();
        this.checkIsTMBManEQMainAvailable();
        this.checkIsBalanceFaderMainAvailable();
        ServiceManager.logger.info(16).append("Sound Info: ").append(ASLSoundData.getDescription2()).log();
    }

    static Class class$(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new NoClassDefFoundError().initCause(classNotFoundException);
        }
    }

    public class StateSoundDPHandlingInit
    extends AbstractHsmState {
        private HsmSoundDPHandling target;
        private final HsmSoundDPHandling this$0;

        public StateSoundDPHandlingInit(HsmSoundDPHandling hsmSoundDPHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundDPHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 2: {
                    this.target.initDSI();
                    this.target.dsiAudioManagement.setNotification(1, this.target.dsiAudioManagementListener);
                    this.writeSoundDefaultDPValues();
                    ServiceManager.adaptionApi.requestConfigManagerPersCoding(this.target.getTargetId(), 100001);
                    break;
                }
                case 100001: {
                    if (eventGeneric.getResult() != 0 || eventGeneric.getInt(2) != 28180695 || eventGeneric.getLong(3) != 1L) break;
                    ASLSoundData.mCodingData = (Coding)eventGeneric.getObject(1);
                    int n = ASLSoundData.mCodingData.getValue(49);
                    this.this$0.info().append("Sound received coding data. Sound System: ").append(n).log();
                    AbstractASLHsmTarget.writeBooleanToDatapool((int)1810011, (n == 4 ? 1 : 0) != 0);
                    ASLSoundData.arkamysAvailable = SoundUtil.isSkoda() && n == 4;
                    AbstractASLHsmTarget.writeBooleanToDatapool((int)1810029, (boolean)ASLSoundData.arkamysAvailable);
                    AbstractASLHsmTarget.writeBooleanToDatapool((int)1810025, (boolean)ASLSoundData.arkamysAvailable);
                    this.this$0.checkDynAudioFunctionsAvailable();
                    this.this$0.checkAllBrandAndAmpDependingFunctions();
                    break;
                }
                case 4: {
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
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1469, (int)0);
                if (!this.target.getHsm().isActive(this.this$0.stateHandling)) {
                    this.trans(this.this$0.stateHandling);
                }
            } else {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1469, (int)1);
                AbstractASLHsmTarget.writeBooleanToDatapool((int)4138, (boolean)false);
                this.this$0.activeEntConnection = -1;
                this.this$0.activeConnection = -1;
            }
        }

        private void writeSoundDefaultDPValues() {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1469, (int)1);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)4138, (boolean)false);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)3629, (boolean)false);
            AbstractASLHsmTarget.writeFlagVectorToDatapool((int)1513, (boolean[])ASLSoundPropertyManager.TM_BOR_MANUAL_EQ_AVAILABLE_NEW__DEFAULT_VALUE);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1504, (boolean)false);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1506, (boolean)false);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1511, (boolean)false);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1505, (boolean)false);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1512, (boolean)false);
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1484, (int)0);
            AbstractASLHsmTarget.writeIntegerToDatapool((int)2789, (int)0);
            AbstractASLHsmTarget.writeIntegerToDatapool((int)2672, (int)0);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810014, (boolean)true);
            Object[] objectArray = new SoundEqualizerBandCollector[5];
            for (int i = 0; i < 5; ++i) {
                objectArray[i] = new SoundEqualizerBandCollector(0, 0);
            }
            ListManager.getGenericASLList((int)1536).updateList(objectArray);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810048, (boolean)false);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810050, (boolean)false);
        }
    }

    public class StateSoundDPHandlingHandling
    extends AbstractHsmState {
        private HsmSoundDPHandling target;
        private int balanceFader_balanceValue;
        private int balanceFader_faderValue;
        private boolean soundSettingsTriggered;
        private boolean isAudioFeedbackActive;
        private final HsmSoundDPHandling this$0;

        public StateSoundDPHandlingHandling(HsmSoundDPHandling hsmSoundDPHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundDPHandling;
            super(hsm, string, hsmState);
            this.target = this.this$0;
            this.balanceFader_balanceValue = 0;
            this.balanceFader_faderValue = 0;
            this.soundSettingsTriggered = false;
            this.isAudioFeedbackActive = false;
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 2: {
                    this.target.dsiAudioManagement.setNotification(new int[]{2, 3}, this.target.dsiAudioManagementListener);
                    this.target.dsiSound.setNotification(new int[]{24, 2, 4, 9, 21, 3, 5, 10, 12, 13, 14, 17, 18, 48, 19, 20, 22, 34, 26, 31, 32, 33, 27, 28, 35, 45, 43, 44, 42, 49, 47, 38, 55}, this.target.dsiSoundListener);
                    this.target.dsiSound.setNotification(39, this.target.dsiSoundListener);
                    this.initFromPersistence();
                    this.this$0.aslNavigationServices.isServiceAvailable();
                    break;
                }
                case 1073743083: {
                    int n = eventGeneric.getInt(0);
                    this.isAudioFeedbackActive = n != 0;
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiAudioManagementUpdateActiveConnection(int n, int n2, int n3) {
            if (this.target.isTraceEnabled()) {
                this.target.trace().append("[SoundDPHandling] recieved updateActiveConnection: ").append(n);
            }
            this.this$0.activeConnection = n;
            if (this.this$0.activeEntConnection != -1) {
                AbstractASLHsmTarget.writeBooleanToDatapool((int)4138, (SoundUtil.isEntSource(n) || SoundUtil.isOtherSoundSetupAccessibleSource(n) ? 1 : 0) != 0);
            }
            int n4 = 0;
            switch (n) {
                case 15: 
                case 31: 
                case 32: 
                case 33: 
                case 34: 
                case 35: 
                case 84: 
                case 85: {
                    n4 = 3;
                    break;
                }
                case 87: 
                case 95: 
                case 98: 
                case 99: 
                case 103: 
                case 104: 
                case 106: 
                case 151: 
                case 157: 
                case 165: 
                case 210: 
                case 212: 
                case 218: 
                case 225: 
                case 226: 
                case 227: 
                case 228: 
                case 241: 
                case 246: {
                    n4 = 2;
                    break;
                }
                case 83: 
                case 116: 
                case 117: 
                case 220: 
                case 221: 
                case 235: 
                case 242: {
                    n4 = 1;
                    break;
                }
                case 86: 
                case 112: 
                case 113: 
                case 114: 
                case 115: 
                case 118: 
                case 119: 
                case 126: 
                case 127: 
                case 152: 
                case 155: 
                case 158: 
                case 161: 
                case 168: 
                case 171: 
                case 219: 
                case 243: 
                case 244: {
                    n4 = 4;
                    break;
                }
                default: {
                    n4 = 0;
                }
            }
            SoundHASUpdater.setVolumeContainerSource(n4);
            if (this.this$0.activeEntConnection == n || n == 8) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1472, (int)0);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1468, (int)1);
                if (n == 8) {
                    AbstractASLHsmTarget.writeIntegerToDatapool((int)1493, (int)0);
                    SoundHASUpdater.setVolumeContainerVolume(1493, 0);
                }
                return;
            }
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1472, (int)n4);
            int n5 = SoundUtil.getActiveAudioComponent(n);
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1468, (int)n5);
        }

        public void dsiAudioManagementUpdateActiveEntertainmentConnection(int n, int n2, int n3) throws GenericEventException {
            if (this.target.isTraceEnabled()) {
                this.target.trace().append("[SoundDPHandling] recieved updateActiveEntertainmentConnection: ").append(n).log();
            }
            int n4 = 0;
            switch (n) {
                case 12: 
                case 13: 
                case 26: 
                case 28: 
                case 43: {
                    n4 = 1;
                    ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().setLastConnRadio(true);
                    break;
                }
                case 16: 
                case 17: 
                case 18: 
                case 19: 
                case 20: 
                case 21: 
                case 23: 
                case 24: 
                case 201: 
                case 215: 
                case 216: {
                    n4 = 2;
                    ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().setLastConnRadio(false);
                    break;
                }
                case 214: 
                case 217: {
                    n4 = 4;
                    ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().setLastConnRadio(false);
                    break;
                }
                case 27: {
                    n4 = 5;
                    ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().setLastConnRadio(false);
                    break;
                }
                case 156: 
                case 162: 
                case 167: 
                case 240: {
                    n4 = 6;
                    ASLStartupv7rFactory.getStartupv7rApi().getPersistableEarlyData().setLastConnRadio(false);
                    break;
                }
            }
            if (n != this.this$0.activeEntConnection && n != 9 && n != 0) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1470, (int)n4);
            }
            if (this.this$0.activeEntConnection == -1) {
                AbstractASLHsmTarget.writeBooleanToDatapool((int)4138, (SoundUtil.isEntSource(this.this$0.activeConnection) || SoundUtil.isOtherSoundSetupAccessibleSource(this.this$0.activeConnection) ? 1 : 0) != 0);
            }
            this.this$0.activeEntConnection = n;
            if (!this.soundSettingsTriggered && this.this$0.activeConnection == 8 && this.this$0.activeEntConnection != 0) {
                this.this$0.trace("[SoundDPHandling] force update sound settings");
                this.soundSettingsTriggered = true;
                this.getSoundSettings();
            }
        }

        public void dsiSoundUpdateActiveAmplifierCapabilities(AmplifierCapabilities amplifierCapabilities, int n) {
            ASLSoundData.amplifierCapabilities = amplifierCapabilities;
            if (amplifierCapabilities != null) {
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1504, (boolean)amplifierCapabilities.isBalance());
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1506, (boolean)amplifierCapabilities.isFader());
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1511, (boolean)amplifierCapabilities.isSubwoofer());
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1505, (boolean)false);
                this.handleAmplifierType2(amplifierCapabilities.amplifier);
                this.this$0.checkIsBalanceFaderMainAvailable();
            }
        }

        private void handleAmplifierType2(int n) {
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1507, (boolean)SoundUtil.isAmpInternal(n));
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1508, (!SoundUtil.isAmpInternal(n) ? 1 : 0) != 0);
            this.this$0.checkDynAudioFunctionsAvailable();
            this.this$0.checkAllBrandAndAmpDependingFunctions();
            boolean bl = n == 25;
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810013, (boolean)bl);
        }

        public void dsiSoundUpdateInputGainOffset(int n, int n2, short s, int n3) {
            short s2 = 0;
            switch (n) {
                case 21: 
                case 217: {
                    s2 = (short)ASLSoundData.convertBTGainDSI2ASL(s);
                    AbstractASLHsmTarget.writeIntegerToDatapool((int)1498, (int)s2);
                    AbstractASLHsmTarget.writeIntegerToDatapool((int)1810008, (int)s2);
                    break;
                }
                case 16: 
                case 215: 
                case 216: {
                    s2 = (short)ASLSoundData.convertAuxIpodAVGainDSI2ASL(s);
                    AbstractASLHsmTarget.writeIntegerToDatapool((int)1471, (int)s2);
                    AbstractASLHsmTarget.writeIntegerToDatapool((int)1810009, (int)s2);
                    break;
                }
            }
        }

        public void dsiSoundUpdatePresetPositionList(int n, int n2) {
            if (Util.isBitSet((int)1, (int)n) && Util.isBitSet((int)2, (int)n) && (ServiceManager.configManagerDiag.isFeatureFlagSet(354) || Util.isBitSet((int)4, (int)n))) {
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1512, (boolean)true);
            } else {
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1512, (boolean)false);
            }
            ASLSoundData.presetPositionList = n;
            ASLSoundData.dynaudioPresetPositionAvailable = Util.isBitSet((int)1, (int)n) && Util.isBitSet((int)2, (int)n) && Util.isBitSet((int)4, (int)n) && Util.isBitSet((int)8, (int)n);
            this.this$0.checkDynAudioFunctionsAvailable();
            this.this$0.checkIsDynaudioFocusPresetAvailable();
            this.this$0.checkIsCantonSoundFocusAvailable();
            this.this$0.checkIsSurroundAvailable();
            this.this$0.checkIsSeatOrSkodaSoundFocusAvailable();
            this.this$0.checkIsBeatsFocusPresetAvailable();
            this.this$0.checkIsBalanceFaderMainAvailable();
        }

        public void dsiSoundUpdatePresetPosition(int n, int n2, int n3, int n4) {
            if (Util.isBitSet((int)1, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1484, (int)0);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)2789, (int)0);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3422, (int)2);
                ASLSoundData.arkamysDreiDSound = false;
                ASLSoundData.arkamysVirtualSubwoofer = false;
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810007, (boolean)ASLSoundData.arkamysDreiDSound);
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810002, (boolean)ASLSoundData.arkamysVirtualSubwoofer);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810005, (int)0);
            } else if (Util.isBitSet((int)2, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1484, (int)1);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)2789, (int)1);
                if (SoundUtil.isSkoda()) {
                    AbstractASLHsmTarget.writeIntegerToDatapool((int)2789, (int)2);
                }
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3422, (int)0);
                ASLSoundData.arkamysDreiDSound = false;
                ASLSoundData.arkamysVirtualSubwoofer = false;
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810007, (boolean)ASLSoundData.arkamysDreiDSound);
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810002, (boolean)ASLSoundData.arkamysVirtualSubwoofer);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810004, (int)2);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810005, (int)1);
            } else if (Util.isBitSet((int)4, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1484, (int)2);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3422, (int)1);
                ASLSoundData.arkamysDreiDSound = true;
                ASLSoundData.arkamysVirtualSubwoofer = false;
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810007, (boolean)ASLSoundData.arkamysDreiDSound);
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810002, (boolean)ASLSoundData.arkamysVirtualSubwoofer);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810005, (int)2);
            } else if (Util.isBitSet((int)8, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3422, (int)3);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)2789, (int)1);
                ASLSoundData.arkamysDreiDSound = true;
                ASLSoundData.arkamysVirtualSubwoofer = true;
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810007, (boolean)ASLSoundData.arkamysDreiDSound);
                AbstractASLHsmTarget.writeBooleanToDatapool((int)1810002, (boolean)ASLSoundData.arkamysVirtualSubwoofer);
            } else if (Util.isBitSet((int)16, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810004, (int)0);
            } else if (Util.isBitSet((int)32, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810004, (int)1);
            }
        }

        public void dsiSoundUpdatePresetEQList(int n, int n2) {
            int n3 = 0;
            if (Util.isBitSet((int)1, (int)n)) {
                ++n3;
            }
            if (Util.isBitSet((int)2, (int)n)) {
                ++n3;
            }
            Object[] objectArray = new Integer[n3];
            if (n3 > 0) {
                int n4 = 0;
                if (Util.isBitSet((int)1, (int)n)) {
                    objectArray[n4++] = RuntimeUtil.valueOf((int)0);
                }
                if (Util.isBitSet((int)2, (int)n)) {
                    objectArray[n4++] = RuntimeUtil.valueOf((int)1);
                }
            }
            ListManager.getGenericASLList((int)1477).updateList(objectArray);
            ASLSoundData.presetEQList = n;
            ASLSoundData.dynaudioPresetEQAvailable = Util.isBitSet((int)1, (int)n) && Util.isBitSet((int)2, (int)n) && Util.isBitSet((int)4, (int)n) && Util.isBitSet((int)8, (int)n);
            this.this$0.checkDynAudioFunctionsAvailable();
            this.this$0.checkIsDynaudioCharacterPresetAvailable();
            this.this$0.checkIsCantonSoundPresetAvailable();
            this.this$0.checkIsSoundCharactersAvailable();
            this.this$0.checkIsTMBManEQMainAvailable();
        }

        public void dsiSoundUpdatePresetEQ(int n, int n2, int n3, int n4) {
            if (Util.isBitSet((int)1, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3423, (int)0);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)2672, (int)0);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810006, (int)0);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810012, (int)0);
            } else if (Util.isBitSet((int)2, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)2672, (int)1);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3423, (int)2);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810006, (int)2);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810012, (int)3);
            } else if (Util.isBitSet((int)4, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3423, (int)1);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810006, (int)4);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810012, (int)1);
            } else if (Util.isBitSet((int)8, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)3423, (int)3);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810006, (int)1);
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810012, (int)2);
            } else if (Util.isBitSet((int)128, (int)n3)) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810006, (int)3);
            }
            ASLSoundData.presetEQ = n3;
        }

        public void dsiSoundUpdateSurroundLevel(int n, int n2, short s, int n3) throws GenericEventException {
            ASLSoundData.dynAudSurrDSI_current = s;
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1490, (int)s);
            int n4 = ASLSoundData.convertDynAudSurrLev_DSI2ASL(s);
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1810001, (int)n4);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810042, (boolean)SoundUtil.isDynaudioPrologicActivated());
            this.checkDynAudProLogicIconVisibleState();
        }

        public void dsiSoundUpdateSurroundOnOff(int n, int n2, boolean bl, int n3) throws GenericEventException {
            ASLSoundData.surroundOnOff = bl;
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810018, (boolean)bl);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)2929, (boolean)bl);
            this.checkDynAudProLogicIconVisibleState();
        }

        public void dsiSoundUpdateSurrLevelRange(int n, int n2, int n3) {
            SoundToneSettingsCantonSurroundLimitCollector soundToneSettingsCantonSurroundLimitCollector = (SoundToneSettingsCantonSurroundLimitCollector)ListManager.getGenericASLList((int)1515).getRowItem(0);
            soundToneSettingsCantonSurroundLimitCollector.sound_tone_settings_canton_surround_min = n;
            soundToneSettingsCantonSurroundLimitCollector.sound_tone_settings_canton_surround_max = n2;
            ListManager.getGenericASLList((int)1515).updateList(ListManager.getGenericASLList((int)1515).getDSIObjects());
            ASLSoundData.setDynAudSurrLevDSI(n, n2);
            this.this$0.checkIsDynaudioSurroundLevelAvailable();
            this.this$0.checkIsCantonSurroundAvailable();
        }

        public void dsiSoundUpdateLoweringEntertainment(int n, int n2, int n3, short s, int n4) {
            if (n3 == 1) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1494, (int)s);
            }
            if (n3 == 0) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1810037, (int)s);
            }
        }

        public void dsiSoundUpdateNoiseCompensation(int n, int n2, short s, int n3) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1488, (int)s);
        }

        public void dsiSoundUpdateEqualizer(int[] nArray, int[] nArray2, int n) {
            this.updateEqualizerBandsAndValues(nArray, nArray2, n);
        }

        public void dsiSoundUpdateEqualizerRange(int n, int n2, int[] nArray, int n3) {
            this.updateEqualizerBandsAndValues(nArray, null, n3);
            ASLSoundData.equalizerFrequencies = nArray;
            if (SoundUtil.isTMBAvailable(ASLSoundData.equalizerFrequencies)) {
                AbstractASLHsmTarget.writeFlagVectorToDatapool((int)1513, (boolean[])new boolean[]{true, false});
            } else {
                AbstractASLHsmTarget.writeFlagVectorToDatapool((int)1513, (boolean[])new boolean[]{false, true});
            }
            this.this$0.checkIsTMBManEQMainAvailable();
        }

        private void updateEqualizerBandsAndValues(int[] nArray, int[] nArray2, int n) {
            Object[] objectArray;
            GenericASLList genericASLList;
            if (this.target.isTraceEnabled()) {
                genericASLList = this.target.trace();
                genericASLList.append("[SoundDPHandling] received updateEqualizerBandsAndValues: frequencies:");
                Utils.appendArgs((LogMessage)genericASLList, (Object[])new Object[]{nArray});
                genericASLList.append(", values: ");
                Utils.appendArgs((LogMessage)genericASLList, (Object[])new Object[]{nArray2});
                genericASLList.append(", validFlag: ").append(n);
                genericASLList.log();
            }
            genericASLList = ListManager.getGenericASLList((int)1536);
            try {
                objectArray = genericASLList.getDSIObjects();
            }
            catch (Exception exception) {
                if (this.target.isTraceEnabled()) {
                    this.target.trace().append("[SoundDPHandling] received updateEqualizerBandsAndValues: ASLList empty ").append(exception.getMessage()).log();
                }
                objectArray = new Object[]{};
            }
            if (Util.isNullOrEmpty((int[])nArray)) {
                genericASLList.updateList(null);
            } else {
                if (null != nArray2) {
                    ASLSoundData.equalizerValues = nArray2;
                }
                if (Util.isNullOrEmpty((Object[])objectArray) || objectArray.length != nArray.length || !(objectArray instanceof SoundEqualizerBandCollector[])) {
                    if (this.target.isTraceEnabled()) {
                        this.target.trace().append("Initial fill or recreate: EQUALIZER_BANDS, recreate=").append(objectArray.length != nArray.length);
                    }
                    Object[] objectArray2 = new SoundEqualizerBandCollector[nArray.length];
                    for (int i = 0; i < nArray.length; ++i) {
                        objectArray2[i] = new SoundEqualizerBandCollector(nArray[i], null == nArray2 ? 0 : nArray2[i]);
                    }
                    genericASLList.updateList(objectArray2);
                } else {
                    int n2;
                    Object[] objectArray3 = (SoundEqualizerBandCollector[])objectArray;
                    if (null != nArray2) {
                        if (this.target.isTraceEnabled()) {
                            this.target.trace("Update band values");
                        }
                        for (n2 = 0; n2 < objectArray3.length; ++n2) {
                            ((SoundEqualizerBandCollector)objectArray3[n2]).sound_equalizer_band_value = nArray2[n2];
                        }
                    }
                    if (nArray.length >= 5 && nArray[0] != 0 && nArray[2] != 0 && nArray[4] != 0) {
                        if (this.target.isTraceEnabled()) {
                            this.target.trace("Update band frequencies");
                        }
                        for (n2 = 0; n2 < objectArray3.length; ++n2) {
                            ((SoundEqualizerBandCollector)objectArray3[n2]).sound_equalizer_band_frequency = nArray[n2];
                        }
                    }
                    genericASLList.updateList(objectArray3);
                }
            }
        }

        public void dsiSoundUpdateVolumeRange(int n, int n2, int n3) {
            SoundVolumeEntertainmentLimitsCollector soundVolumeEntertainmentLimitsCollector = (SoundVolumeEntertainmentLimitsCollector)ListManager.getGenericASLList((int)1522).getRowItem(0);
            soundVolumeEntertainmentLimitsCollector.sound_volume_entertainment_max = n2;
            soundVolumeEntertainmentLimitsCollector.sound_volume_entertainment_min = n;
            ListManager.getGenericASLList((int)1522).updateList(ListManager.getGenericASLList((int)1522).getDSIObjects());
            ASLSoundData.volumeEntertainmentPopupMax = n2;
            ASLSoundData.volumeEntertainmentPopupMin = n;
            SoundHASUpdater.setVolumeRanges(1493, n, n2);
        }

        public void dsiSoundUpdateVolume(int n, int n2, short s, int n3) {
            if (n == this.this$0.activeEntConnection || n == 4) {
                AbstractASLHsmTarget.writeIntegerToDatapool((int)1493, (int)s);
                SoundHASUpdater.setVolumeContainerVolume(1493, s);
            } else {
                switch (n) {
                    case 99: 
                    case 104: 
                    case 151: 
                    case 157: 
                    case 210: 
                    case 212: 
                    case 218: 
                    case 225: 
                    case 226: 
                    case 227: 
                    case 228: 
                    case 241: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1500, (int)s);
                        SoundHASUpdater.setVolumeContainerVolume(1500, s);
                        break;
                    }
                    case 95: 
                    case 98: 
                    case 103: 
                    case 165: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1500, (int)s);
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1501, (int)s);
                        SoundHASUpdater.setVolumeContainerVolume(1500, s);
                        break;
                    }
                    case 87: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1500, (int)s);
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1501, (int)s);
                        int n4 = ASLSoundData.phoneRangeContainer.getASLItemValue(s);
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1810010, (int)n4);
                        SoundHASUpdater.setVolumeContainerVolume(1500, s);
                        break;
                    }
                    case 124: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1495, (int)s);
                        break;
                    }
                    case 83: 
                    case 116: 
                    case 117: 
                    case 220: 
                    case 221: 
                    case 242: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1496, (int)s);
                        SoundHASUpdater.setVolumeContainerVolume(1496, s);
                        break;
                    }
                    case 235: {
                        if (this.isAudioFeedbackActive) break;
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1496, (int)s);
                        SoundHASUpdater.setVolumeContainerVolume(1496, s);
                        break;
                    }
                    case 86: 
                    case 112: 
                    case 114: 
                    case 115: 
                    case 118: 
                    case 119: 
                    case 126: 
                    case 127: 
                    case 152: 
                    case 155: 
                    case 158: 
                    case 161: 
                    case 168: 
                    case 171: 
                    case 219: 
                    case 243: 
                    case 244: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1502, (int)s);
                        SoundHASUpdater.setVolumeContainerVolume(1502, s);
                        break;
                    }
                    case 15: 
                    case 31: 
                    case 32: 
                    case 33: 
                    case 34: 
                    case 35: 
                    case 84: 
                    case 85: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1503, (int)s);
                        SoundHASUpdater.setVolumeContainerVolume(1503, s);
                        break;
                    }
                    case 262: {
                        AbstractASLHsmTarget.writeIntegerToDatapool((int)1810038, (int)(s - ASLSoundData.iccMin));
                        break;
                    }
                }
            }
        }

        public void dsiSoundUpdateOnVolumeLimit(int n, int n2) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1499, (int)n);
        }

        public void dsiSoundUpdateSubwoofer(int n, int n2, short s, int n3) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1491, (int)s);
        }

        public void dsiSoundUpdateBalance(int n, int n2, short s, int n3) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1485, (int)s);
            this.checkInitialDynaudioFocusMode(n, s, ASLSoundData.entFader);
            this.balanceFader_balanceValue = s;
            this.handleUpdateBalanceFader();
        }

        public void dsiSoundUpdateFader(int n, int n2, short s, int n3) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1487, (int)s);
            this.checkInitialDynaudioFocusMode(n, ASLSoundData.entBalance, s);
            this.balanceFader_faderValue = s;
            this.handleUpdateBalanceFader();
        }

        public void dsiSoundUpdateBass(int n, int n2, short s, int n3) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1486, (int)s);
            this.checkInitialDynaudioCharacterMode(n, ASLSoundData.entTreble, ASLSoundData.entMiddle, s);
        }

        public void dsiSoundUpdateMiddle(int n, int n2, short s, int n3) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1489, (int)s);
            this.checkInitialDynaudioCharacterMode(n, ASLSoundData.entTreble, s, ASLSoundData.entBass);
        }

        public void dsiSoundUpdateTreble(int n, int n2, short s, int n3) {
            AbstractASLHsmTarget.writeIntegerToDatapool((int)1492, (int)s);
            this.checkInitialDynaudioCharacterMode(n, s, ASLSoundData.entMiddle, ASLSoundData.entBass);
        }

        public void dsiSoundUpdateBalanceRange(int n, int n2, int n3) {
            SoundToneSettingsBalanceLimitCollector soundToneSettingsBalanceLimitCollector = (SoundToneSettingsBalanceLimitCollector)ListManager.getGenericASLList((int)1514).getRowItem(0);
            soundToneSettingsBalanceLimitCollector.sound_tone_settings_balance_min = n;
            soundToneSettingsBalanceLimitCollector.sound_tone_settings_balance_max = n2;
            ListManager.getGenericASLList((int)1514).updateList(ListManager.getGenericASLList((int)1514).getDSIObjects());
            SoundHASUpdater.setBalanceFaderRangesContainerBalance(n, n2);
        }

        public void dsiSoundUpdateBassRange(int n, int n2, int n3) {
            SoundToneSettingsBassLimitCollector soundToneSettingsBassLimitCollector = (SoundToneSettingsBassLimitCollector)ListManager.getGenericASLList((int)1516).getRowItem(0);
            soundToneSettingsBassLimitCollector.sound_tone_settings_bass_min = n;
            soundToneSettingsBassLimitCollector.sound_tone_settings_bass_max = n2;
            ListManager.getGenericASLList((int)1516).updateList(ListManager.getGenericASLList((int)1516).getDSIObjects());
        }

        public void dsiSoundUpdateMiddleRange(int n, int n2, int n3) {
            SoundToneSettingsMiddleLimitCollector soundToneSettingsMiddleLimitCollector = (SoundToneSettingsMiddleLimitCollector)ListManager.getGenericASLList((int)1519).getRowItem(0);
            soundToneSettingsMiddleLimitCollector.sound_tone_settings_middle_min = n;
            soundToneSettingsMiddleLimitCollector.sound_tone_settings_middle_max = n2;
            ListManager.getGenericASLList((int)1519).updateList(ListManager.getGenericASLList((int)1519).getDSIObjects());
        }

        public void dsiSoundUpdateFaderRange(int n, int n2, int n3) {
            SoundToneSettingsFaderLimitCollector soundToneSettingsFaderLimitCollector = (SoundToneSettingsFaderLimitCollector)ListManager.getGenericASLList((int)1517).getRowItem(0);
            soundToneSettingsFaderLimitCollector.sound_tone_settings_fader_min = n;
            soundToneSettingsFaderLimitCollector.sound_tone_settings_fader_max = n2;
            ListManager.getGenericASLList((int)1517).updateList(ListManager.getGenericASLList((int)1517).getDSIObjects());
            SoundHASUpdater.setBalanceFaderRangesContainerFader(n, n2);
        }

        public void dsiSoundUpdateTrebleRange(int n, int n2, int n3) {
            SoundToneSettingsTrebleLimitCollector soundToneSettingsTrebleLimitCollector = (SoundToneSettingsTrebleLimitCollector)ListManager.getGenericASLList((int)1521).getRowItem(0);
            soundToneSettingsTrebleLimitCollector.sound_tone_settings_treble_min = n;
            soundToneSettingsTrebleLimitCollector.sound_tone_settings_treble_max = n2;
            ListManager.getGenericASLList((int)1521).updateList(ListManager.getGenericASLList((int)1521).getDSIObjects());
        }

        public void dsiSoundUpdateSubwooferRange(int n, int n2, int n3) {
            SoundToneSettingsSubwooferLimitCollector soundToneSettingsSubwooferLimitCollector = (SoundToneSettingsSubwooferLimitCollector)ListManager.getGenericASLList((int)1520).getRowItem(0);
            soundToneSettingsSubwooferLimitCollector.sound_tone_settings_subwoofer_min = n;
            soundToneSettingsSubwooferLimitCollector.sound_tone_settings_subwoofer_max = n2;
            ListManager.getGenericASLList((int)1520).updateList(ListManager.getGenericASLList((int)1520).getDSIObjects());
        }

        public void dsiSoundUpdateNoiseCompensationRange(int n, int n2, int n3) {
            SoundToneSettingsGALALimitCollector soundToneSettingsGALALimitCollector = (SoundToneSettingsGALALimitCollector)ListManager.getGenericASLList((int)1518).getRowItem(0);
            soundToneSettingsGALALimitCollector.sound_tone_settings_gala_min = n;
            soundToneSettingsGALALimitCollector.sound_tone_settings_gala_max = n2;
            ListManager.getGenericASLList((int)1518).updateList(ListManager.getGenericASLList((int)1518).getDSIObjects());
        }

        public void dsiSoundUpdateOnVolumeLimitRange(int n, int n2, int n3) {
            if (this.target.isTraceEnabled()) {
                this.target.trace().append("[SoundDPHandling] recieved updateOnVolumeLimitRange: minRange:").append(n).append(", maxRange: ").append(n2).log();
            }
            SoundVolumeOnVolumeSetupiLimitCollector soundVolumeOnVolumeSetupiLimitCollector = (SoundVolumeOnVolumeSetupiLimitCollector)ListManager.getGenericASLList((int)1526).getRowItem(0);
            soundVolumeOnVolumeSetupiLimitCollector.sound_volume_on_volume_setup_min = n;
            soundVolumeOnVolumeSetupiLimitCollector.sound_volume_on_volume_setup_max = n2;
            ListManager.getGenericASLList((int)1526).updateList(ListManager.getGenericASLList((int)1526).getDSIObjects());
        }

        public void dsiSoundUpdateVolumeFocus(int n, int n2, int n3) {
        }

        public void dsiSoundUpdateSubwooferActivity(int n, int n2, boolean bl, int n3) {
            if (this.target.isTraceEnabled()) {
                this.target.trace().append("[SoundDPHandling] recieved updateSubwooferActivity: con:").append(n).append(", activity: ").append(bl).log();
            }
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810014, (boolean)bl);
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810015, (boolean)bl);
        }

        public void dsiSoundUpdateICCAvailable(boolean bl, int n, int n2) {
            this.this$0.info().append("Sound update ICC available: ").append(bl).log();
            AbstractASLHsmTarget.writeBooleanToDatapool((int)1810040, (boolean)bl);
            ASLSoundData.iCCAvailable = bl;
        }

        private void initFromPersistence() {
            this.this$0.info().append("Sound set EQ mode from persistence: ").append(ASLSoundData.persistence.getEqMode() == 0 ? "custom" : "preset").log();
            AbstractASLHsmTarget.writeIntegerToDatapool((int)3420, (int)ASLSoundData.persistence.getEqMode());
        }

        private void handleUpdateBalanceFader() {
            SoundBalanceFaderCollector soundBalanceFaderCollector = (SoundBalanceFaderCollector)ListManager.getGenericASLList((int)3529).getRowItem(0);
            soundBalanceFaderCollector.sound_balance_fader__balance = this.balanceFader_balanceValue;
            soundBalanceFaderCollector.sound_balance_fader__fader = this.balanceFader_faderValue;
            ListManager.getGenericASLList((int)3529).updateList(ListManager.getGenericASLList((int)3529).getDSIObjects());
            SoundHASUpdater.setBalanceFaderContainer(this.balanceFader_balanceValue, this.balanceFader_faderValue);
        }

        private void checkInitialDynaudioCharacterMode(int n, short s, short s2, short s3) {
            if (SoundUtil.isEntSource(n)) {
                ASLSoundData.entTreble = s;
                ASLSoundData.entMiddle = s2;
                ASLSoundData.entBass = s3;
            }
        }

        private void checkInitialDynaudioFocusMode(int n, short s, short s2) {
            if (SoundUtil.isVW() && ASLSoundData.initialDynaudioFocusMode == -1 && SoundUtil.isEntSource(n)) {
                ASLSoundData.entBalance = s;
                ASLSoundData.entFader = s2;
                if (ASLSoundData.entBalance != -999 && ASLSoundData.entFader != -999) {
                    if (ASLSoundData.entBalance == 0 && ASLSoundData.entFader == 0) {
                        ASLSoundData.initialDynaudioFocusMode = 1;
                        this.this$0.trace("[SoundDPHandling] set initialDynaudioFocusMode PRESET");
                    } else {
                        ASLSoundData.initialDynaudioFocusMode = 0;
                        this.this$0.trace("[SoundDPHandling] set initialDynaudioFocusMode CUSTOM");
                    }
                    AbstractASLHsmTarget.writeIntegerToDatapool((int)3421, (int)ASLSoundData.initialDynaudioFocusMode);
                }
            }
        }

        private void checkDynAudProLogicIconVisibleState() throws GenericEventException {
            if (ASLSoundData.dynAudProLogicIconVisible && (!SoundUtil.isDynaudioPrologicActivated() || !ASLSoundData.surroundOnOff) || !ASLSoundData.dynAudProLogicIconVisible && SoundUtil.isDynaudioPrologicActivated() && ASLSoundData.surroundOnOff) {
                ASLSoundData.dynAudProLogicIconVisible = !ASLSoundData.dynAudProLogicIconVisible;
                EventGeneric eventGeneric = ServiceManager.mGenericEventFactory.newEvent(4000048);
                eventGeneric.setBoolean(0, ASLSoundData.dynAudProLogicIconVisible);
                this.this$0.send(eventGeneric);
                if (this.this$0.isTraceEnabled()) {
                    this.this$0.trace().append("[SoundDPHandling] Dynaudio ProLogic icon state changed. Is visible: ").append(ASLSoundData.dynAudProLogicIconVisible).log();
                }
            }
        }

        private void getSoundSettings() {
            this.target.dsiSound.getBalance(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getFader(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getTreble(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getMiddle(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getBass(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getEqualizer(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getPresetPosition(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getPresetEQ(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getSubwoofer(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getSurroundLevel(this.this$0.activeEntConnection, 1);
            this.target.dsiSound.getNoiseCompensation(this.this$0.activeEntConnection, 1);
        }
    }
}
