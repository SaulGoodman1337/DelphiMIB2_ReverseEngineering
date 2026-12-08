/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxy
 *  de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory
 *  de.vw.mib.collections.ints.IntObjectOptHashMap
 *  de.vw.mib.collections.ints.IntOptHashSet
 *  de.vw.mib.collections.ints.IntSet
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.GenericEvents
 *  de.vw.mib.genericevents.Target
 *  de.vw.mib.genericevents.hsm.AbstractHsmState
 *  de.vw.mib.genericevents.hsm.Hsm
 *  de.vw.mib.genericevents.hsm.HsmState
 *  edu.emory.mathcs.backport.java.util.Arrays
 *  org.dsi.ifc.base.DSIListener
 *  org.dsi.ifc.media.AudioRoute
 *  org.dsi.ifc.media.DSIMediaRouter
 *  org.dsi.ifc.media.DSIMediaRouterListener
 */
package de.vw.mib.asl.internal.sound;

import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory;
import de.vw.mib.asl.internal.sound.AbstractASLHsmSoundTarget;
import de.vw.mib.asl.internal.sound.SoundUtil;
import de.vw.mib.collections.ints.IntObjectOptHashMap;
import de.vw.mib.collections.ints.IntOptHashSet;
import de.vw.mib.collections.ints.IntSet;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.genericevents.Target;
import de.vw.mib.genericevents.hsm.AbstractHsmState;
import de.vw.mib.genericevents.hsm.Hsm;
import de.vw.mib.genericevents.hsm.HsmState;
import edu.emory.mathcs.backport.java.util.Arrays;
import org.dsi.ifc.audio.DSIAudioManagement;
import org.dsi.ifc.audio.DSIAudioManagementListener;
import org.dsi.ifc.base.DSIListener;
import org.dsi.ifc.media.AudioRoute;
import org.dsi.ifc.media.DSIMediaRouter;
import org.dsi.ifc.media.DSIMediaRouterListener;

public final class HsmSoundMediaRouterHandling
extends AbstractASLHsmSoundTarget {
    protected DSIAudioManagement dsiAudioManagement;
    protected DSIAudioManagementListener dsiAudioManagementListener;
    protected DSIMediaRouter dsiMediaRouter;
    protected DSIMediaRouterListener dsiMediaRouterListener;
    protected final HsmState stateInit;
    protected final HsmState stateMain;
    HsmSoundMediaRouterHandling target;
    protected final AudioRoute[] mediaRoutes;
    protected final int dummyDIOPhoneRinger;
    private static final IntObjectOptHashMap AUDIO_ROUTES_MAP = new IntObjectOptHashMap(25);
    static IntSet startedMLConnections;
    static IntSet startedCarPlayConnections;
    static IntSet startedAndroidAutoConnections;
    static boolean internalMedia;
    static Class class$org$dsi$ifc$audio$DSIAudioManagement;
    static Class class$org$dsi$ifc$media$DSIMediaRouter;
    static Class class$org$dsi$ifc$audio$DSIAudioManagementListener;
    static Class class$org$dsi$ifc$media$DSIMediaRouterListener;

    protected void initDSI() {
        DSIProxy dSIProxy = DSIProxyFactory.getDSIProxyAPI().getDSIProxy();
        this.dsiAudioManagement = (DSIAudioManagement)dSIProxy.getService((Target)this, class$org$dsi$ifc$audio$DSIAudioManagement == null ? (class$org$dsi$ifc$audio$DSIAudioManagement = HsmSoundMediaRouterHandling.class$("org.dsi.ifc.audio.DSIAudioManagement")) : class$org$dsi$ifc$audio$DSIAudioManagement);
        this.dsiMediaRouter = (DSIMediaRouter)dSIProxy.getService((Target)this, class$org$dsi$ifc$media$DSIMediaRouter == null ? (class$org$dsi$ifc$media$DSIMediaRouter = HsmSoundMediaRouterHandling.class$("org.dsi.ifc.media.DSIMediaRouter")) : class$org$dsi$ifc$media$DSIMediaRouter);
        this.dsiAudioManagementListener = (DSIAudioManagementListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$audio$DSIAudioManagementListener == null ? (class$org$dsi$ifc$audio$DSIAudioManagementListener = HsmSoundMediaRouterHandling.class$("org.dsi.ifc.audio.DSIAudioManagementListener")) : class$org$dsi$ifc$audio$DSIAudioManagementListener);
        this.dsiMediaRouterListener = (DSIMediaRouterListener)dSIProxy.getAdapterFactory().createDSIListenerMethodAdapter(this.getHsm(), class$org$dsi$ifc$media$DSIMediaRouterListener == null ? (class$org$dsi$ifc$media$DSIMediaRouterListener = HsmSoundMediaRouterHandling.class$("org.dsi.ifc.media.DSIMediaRouterListener")) : class$org$dsi$ifc$media$DSIMediaRouterListener);
        dSIProxy.addResponseListener((Target)this, class$org$dsi$ifc$audio$DSIAudioManagementListener == null ? (class$org$dsi$ifc$audio$DSIAudioManagementListener = HsmSoundMediaRouterHandling.class$("org.dsi.ifc.audio.DSIAudioManagementListener")) : class$org$dsi$ifc$audio$DSIAudioManagementListener, (DSIListener)this.dsiAudioManagementListener);
    }

    public int getRoute(AudioRoute[] audioRouteArray) {
        if (audioRouteArray == null) {
            return 0;
        }
        for (int i = 0; i < audioRouteArray.length; ++i) {
            AudioRoute audioRoute = audioRouteArray[i];
            if (audioRoute.getRoutingInput() == 1 && audioRoute.getRoutingOutput() == 1) {
                return 1;
            }
            if (audioRoute.getRoutingInput() == 3 && audioRoute.getRoutingOutput() == 1) {
                return 3;
            }
            if (audioRoute.getRoutingInput() == 4 && audioRoute.getRoutingOutput() == 1) {
                return 4;
            }
            if (audioRoute.getRoutingInput() == 5 && audioRoute.getRoutingOutput() == 1) {
                return 5;
            }
            if (audioRoute.getRoutingInput() != 33 || audioRoute.getRoutingOutput() != 1) continue;
            return 33;
        }
        return 0;
    }

    void setRoutes(int n) {
        AudioRoute[] audioRouteArray = (AudioRoute[])AUDIO_ROUTES_MAP.get(n);
        if (audioRouteArray != null) {
            this.setAudioRoutes(audioRouteArray);
        } else if (SoundUtil.isEntSource(n) && !SoundUtil.isSmartphoneEntertainmentSource(n) && !internalMedia) {
            this.setAudioRoutes(this.mediaRoutes);
        } else if (this.isTraceEnabled()) {
            this.trace().append("[SoundMediaRouter] no route to set for connection ").append(n).log();
        }
    }

    void setAudioRoutes(AudioRoute[] audioRouteArray) {
        if (this.isTraceEnabled()) {
            this.trace().append("[SoundMediaRouter] setAudioRoutes ").append(Arrays.toString((Object[])audioRouteArray)).log();
        }
        this.dsiMediaRouter.setAudioRoutes(audioRouteArray);
    }

    public HsmSoundMediaRouterHandling(GenericEvents genericEvents, String string) throws Exception {
        super(genericEvents, string);
        this.stateInit = new StateSoundMediaRouterInit(this, this.hsm, "SoundMediaRouterInit", this.getWorkStateParent());
        this.stateMain = new StateSoundMediaRouterMain(this, this.hsm, "SoundMediaRouterMain", this.stateInit);
        this.target = this;
        this.mediaRoutes = new AudioRoute[]{new AudioRoute(1, 1, 0)};
        this.dummyDIOPhoneRinger = 95;
    }

    protected HsmState getDefaultState() {
        return this.stateInit;
    }

    public int getDefaultTargetId() {
        return 1390004;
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
        AUDIO_ROUTES_MAP.put(154, (Object)new AudioRoute[]{new AudioRoute(11, 3, 0)});
        AUDIO_ROUTES_MAP.put(151, (Object)new AudioRoute[]{new AudioRoute(19, 5, 0)});
        AUDIO_ROUTES_MAP.put(152, (Object)new AudioRoute[]{new AudioRoute(12, 4, 0)});
        AUDIO_ROUTES_MAP.put(162, (Object)new AudioRoute[]{new AudioRoute(4, 1, 0)});
        AUDIO_ROUTES_MAP.put(153, (Object)new AudioRoute[]{new AudioRoute(26, 23, 0)});
        AUDIO_ROUTES_MAP.put(163, (Object)new AudioRoute[]{new AudioRoute(26, 23, 0)});
        AUDIO_ROUTES_MAP.put(SoundUtil.getConnectionCarPlayRingtone(), (Object)new AudioRoute[]{new AudioRoute(4, 1, 0)});
        AUDIO_ROUTES_MAP.put(160, (Object)new AudioRoute[]{new AudioRoute(14, 3, 0)});
        AUDIO_ROUTES_MAP.put(158, (Object)new AudioRoute[]{new AudioRoute(5, 1, 0)});
        AUDIO_ROUTES_MAP.put(156, (Object)new AudioRoute[]{new AudioRoute(5, 1, 0)});
        AUDIO_ROUTES_MAP.put(159, (Object)new AudioRoute[]{new AudioRoute(26, 24, 0)});
        AUDIO_ROUTES_MAP.put(240, (Object)new AudioRoute[]{new AudioRoute(3, 1, 0)});
        AUDIO_ROUTES_MAP.put(242, (Object)new AudioRoute[]{new AudioRoute(17, 3, 0)});
        AUDIO_ROUTES_MAP.put(243, (Object)new AudioRoute[]{new AudioRoute(16, 4, 0)});
        AUDIO_ROUTES_MAP.put(245, (Object)new AudioRoute[]{new AudioRoute(26, 25, 0)});
        AUDIO_ROUTES_MAP.put(244, (Object)new AudioRoute[]{new AudioRoute(17, 3, 0)});
        AUDIO_ROUTES_MAP.put(170, (Object)new AudioRoute[]{new AudioRoute(31, 3, 0)});
        AUDIO_ROUTES_MAP.put(168, (Object)new AudioRoute[]{new AudioRoute(32, 4, 0)});
        AUDIO_ROUTES_MAP.put(167, (Object)new AudioRoute[]{new AudioRoute(33, 1, 0)});
        AUDIO_ROUTES_MAP.put(169, (Object)new AudioRoute[]{new AudioRoute(26, 34, 0)});
        AUDIO_ROUTES_MAP.put(116, (Object)new AudioRoute[]{new AudioRoute(9, 3, 0)});
        AUDIO_ROUTES_MAP.put(117, (Object)new AudioRoute[]{new AudioRoute(9, 3, 0)});
        AUDIO_ROUTES_MAP.put(104, (Object)new AudioRoute[]{new AudioRoute(18, 5, 0)});
        AUDIO_ROUTES_MAP.put(99, (Object)new AudioRoute[]{new AudioRoute(18, 5, 0)});
        AUDIO_ROUTES_MAP.put(113, (Object)new AudioRoute[]{new AudioRoute(26, 22, 0)});
        AUDIO_ROUTES_MAP.put(112, (Object)new AudioRoute[]{new AudioRoute(10, 4, 0)});
        startedMLConnections = new IntOptHashSet(5);
        startedCarPlayConnections = new IntOptHashSet(5);
        startedAndroidAutoConnections = new IntOptHashSet(5);
        internalMedia = true;
    }

    public class StateSoundMediaRouterInit
    extends AbstractHsmState {
        private final HsmSoundMediaRouterHandling this$0;

        public StateSoundMediaRouterInit(HsmSoundMediaRouterHandling hsmSoundMediaRouterHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundMediaRouterHandling;
            super(hsm, string, hsmState);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 2: {
                    this.this$0.trace("[HsmSoundMediaRouterHandling.Init] entered HSM_ENTRY");
                    this.this$0.target.initDSI();
                    this.this$0.target.dsiMediaRouter.setNotification(2, (DSIListener)this.this$0.target.dsiMediaRouterListener);
                    break;
                }
                case 3: {
                    this.this$0.trace("[HsmSoundMediaRouterHandling.Init] entered HSM_START");
                    this.this$0.setAudioRoutes(this.this$0.mediaRoutes);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiMediaRouterUpdateActiveAudioRoutes(AudioRoute[] audioRouteArray, int n) throws Exception {
            int n2 = this.this$0.getRoute(audioRouteArray);
            switch (n2) {
                case 1: {
                    this.this$0.trace("[HsmSoundMediaRouterInit] updateActiveAudioRoutes found route media, trans to state Media");
                    this.trans(this.this$0.stateMain);
                    break;
                }
                default: {
                    this.this$0.warn().append("[HsmSoundMediaRouterInit] updateActiveAudioRoutes No route found!").log();
                }
            }
        }
    }

    public class StateSoundMediaRouterMain
    extends AbstractHsmState {
        private final HsmSoundMediaRouterHandling this$0;

        public StateSoundMediaRouterMain(HsmSoundMediaRouterHandling hsmSoundMediaRouterHandling, Hsm hsm, String string, HsmState hsmState) {
            this.this$0 = hsmSoundMediaRouterHandling;
            super(hsm, string, hsmState);
        }

        public HsmState handle(EventGeneric eventGeneric) throws Exception {
            HsmState hsmState = null;
            switch (eventGeneric.getReceiverEventId()) {
                case 3: {
                    this.this$0.addObservers(new int[]{4000024, 4000015});
                    break;
                }
                case 4000024: {
                    int n = eventGeneric.getInt(0);
                    this.this$0.setRoutes(n);
                    break;
                }
                default: {
                    hsmState = this.myParent;
                }
            }
            return hsmState;
        }

        public void dsiMediaRouterUpdateActiveAudioRoutes(AudioRoute[] audioRouteArray, int n) throws Exception {
            int n2 = this.this$0.getRoute(audioRouteArray);
            switch (n2) {
                case 1: {
                    this.this$0.trace("[SoundMediaRouterMedia] updateActiveAudioRoutes found route media");
                    internalMedia = true;
                    break;
                }
                case 3: 
                case 4: 
                case 5: 
                case 33: {
                    this.this$0.trace("[SoundMediaRouterMedia] updateActiveAudioRoutes found route smartphone entertainment");
                    internalMedia = false;
                    break;
                }
            }
        }
    }
}
