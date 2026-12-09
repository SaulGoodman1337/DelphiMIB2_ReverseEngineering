/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.ASLPropertyManager
 *  de.vw.mib.asl.api.system.AbtFeatureService
 *  de.vw.mib.asl.api.system.factoryreset.AbstractFactoryResetParticipant
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetCallback
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetComponents
 *  de.vw.mib.asl.api.system.factoryreset.FactoryResetParticipant
 *  de.vw.mib.asl.framework.api.persistence2.AbstractProfileChangeHandler
 *  de.vw.mib.asl.framework.api.persistence2.ProfileChangeListener
 *  de.vw.mib.asl.internal.impl.system.AbstractSystemTarget
 *  de.vw.mib.configuration.ConfigurationManagerDiag
 *  de.vw.mib.genericevents.EventGeneric
 *  de.vw.mib.genericevents.ServiceRegister
 */
package de.vw.mib.asl.internal.system.proximity;

import de.vw.mib.asl.ASLPropertyManager;
import de.vw.mib.asl.api.system.AbtFeatureService;
import de.vw.mib.asl.api.system.factoryreset.AbstractFactoryResetParticipant;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetCallback;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetComponents;
import de.vw.mib.asl.api.system.factoryreset.FactoryResetParticipant;
import de.vw.mib.asl.framework.api.persistence2.AbstractProfileChangeHandler;
import de.vw.mib.asl.framework.api.persistence2.ProfileChangeListener;
import de.vw.mib.asl.internal.impl.system.AbstractSystemTarget;
import de.vw.mib.asl.internal.system.SystemServices;
import de.vw.mib.asl.internal.system.proximity.filter.EnablementProximityFilter;
import de.vw.mib.asl.systemcommon.persistence.SystemCommon;
import de.vw.mib.asl.systemcommon.persistence.SystemCommonPersistenceService;
import de.vw.mib.configuration.ConfigurationManagerDiag;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.ServiceRegister;

public class ProximityEnablementManager
extends AbstractSystemTarget {
    private final ConfigurationManagerDiag configurationManager;
    private final ASLPropertyManager propertyManager;
    private final EnablementProximityFilter enablementFilter;
    private final AbtFeatureService abtFeatureService;
    private final SystemCommonPersistenceService persistenceService;
    private SystemCommon systemCommon;

    public ProximityEnablementManager(SystemServices systemServices, EnablementProximityFilter enablementProximityFilter) {
        super(systemServices.getGenericEvents(), systemServices.getAsl1Logger(), 1420016);
        this.verifyConstructorArguements(enablementProximityFilter);
        this.persistenceService = systemServices.getSystemCommonPersistenceService();
        this.enablementFilter = enablementProximityFilter;
        this.configurationManager = systemServices.getConfigManagerDiag();
        this.propertyManager = systemServices.getPropertyManager();
        this.abtFeatureService = systemServices.getAbtFeatureServiceImpl();
        this.loadPersistedData();
        this.registerEvents(systemServices.getServiceRegister());
        this.updateEnablement();
        this.updateProximityActivity();
        this.setupResetParticipant(systemServices);
        this.persistenceService.addProfileChangeListener((ProfileChangeListener)new AbstractProfileChangeHandler(this){
            private final ProximityEnablementManager this$0;
            {
                this.this$0 = proximityEnablementManager;
            }

            protected void prepareForProfileChange() {
                this.notifyReadyForProfileSwitch();
            }

            protected void changeProfile() {
                this.this$0.loadPersistedData();
                this.this$0.updateEnablement();
                this.this$0.updateProximityActivity();
                this.notifyProfileChanged(true);
            }
        });
    }

    public void gotEvent(EventGeneric eventGeneric) throws Exception {
        switch (eventGeneric.getReceiverEventId()) {
            case 1073743194: {
                this.onToggleProximity();
                break;
            }
        }
    }

    void loadPersistedData() {
        this.systemCommon = this.persistenceService.loadSystemCommon();
    }

    void updateEnablement() {
        boolean bl;
        boolean bl2 = this.systemCommon.isProximityEnabled();
        boolean bl3 = bl = this.abtFeatureService.getProximitySensor() != 0;
        if (this.configurationManager.isFeatureFlagSet(391)) {
            bl = this.configurationManager.isFeatureFlagSet(390);
        }
        boolean bl4 = bl2 && bl;
        this.enablementFilter.enableProximity(bl4);
    }

    void updateProximityActivity() {
        this.propertyManager.valueChangedBoolean(1684, this.systemCommon.isProximityEnabled());
    }

    private void setupResetParticipant(SystemServices systemServices) {
        SystemCommon systemCommon = this.systemCommon;
        ConfigurationManagerDiag configurationManagerDiag = this.configurationManager;
        AbstractFactoryResetParticipant abstractFactoryResetParticipant = new AbstractFactoryResetParticipant(this, systemCommon, configurationManagerDiag){
            private final SystemCommon val$internalSystemCommon;
            private final ConfigurationManagerDiag val$internalConfigurationManager;
            private final ProximityEnablementManager this$0;
            {
                this.this$0 = proximityEnablementManager;
                this.val$internalSystemCommon = systemCommon;
                this.val$internalConfigurationManager = configurationManagerDiag;
            }

            public void reset(FactoryResetCallback factoryResetCallback, int n) {
                this.val$internalSystemCommon.setProximityEnabled(this.val$internalConfigurationManager.getSystemProximityOnDefaultBoolean());
                this.this$0.updateProximityActivity();
                this.this$0.updateEnablement();
                factoryResetCallback.notifyResetDone();
            }
        };
        systemServices.getFactoryResetService().addParticipant((FactoryResetParticipant)abstractFactoryResetParticipant, FactoryResetComponents.SYSTEM);
    }

    private void onToggleProximity() {
        this.systemCommon.setProximityEnabled(!this.systemCommon.isProximityEnabled());
        this.updateProximityActivity();
        this.updateEnablement();
    }

    private void verifyConstructorArguements(EnablementProximityFilter enablementProximityFilter) {
        if (enablementProximityFilter == null) {
            throw new IllegalArgumentException("The enablement filter must not be null.");
        }
    }

    private void registerEvents(ServiceRegister serviceRegister) {
        serviceRegister.addObserver(1073743194, this.getTargetId());
    }
}
