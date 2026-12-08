/*
 * Decompiled with CFR 0.152.
 */
package generated.de.vw.mib.sound.sm;

import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.sm.internal.statemachine.TopStatemachine;
import generated.de.vw.mib.global.datapool.SkinDataPool;
import generated.de.vw.mib.global.sm.internal.activity.StatemachineActivityBase;

public class SoundActivity
extends StatemachineActivityBase {
    private final int subStatemachineId;

    public SoundActivity(TopStatemachine topStatemachine, int n, int n2, int n3, int n4, int n5) {
        super(topStatemachine, n2, n3, n4, n5);
        this.subStatemachineId = n;
    }

    public void performStateEntryAction(int n, boolean bl) {
        switch (this.subStatemachineId) {
            case 504: {
                this.performStateEntryAction_SubPopupPoSoundAlertSoundSetupNotAccessibleDynState(n, bl);
                break;
            }
            case 505: {
                this.performStateEntryAction_SubPopupPoSoundVolumeSoundEntertainmentDynState(n, bl);
                break;
            }
            case 506: {
                this.performStateEntryAction_SubPopupPoSoundVolumeSoundNavDynState(n, bl);
                break;
            }
            case 507: {
                this.performStateEntryAction_SubPopupPoSoundVolumeSoundPhoneDynState(n, bl);
                break;
            }
            case 508: {
                this.performStateEntryAction_SubPopupPoSoundVolumeSoundSdsDynState(n, bl);
                break;
            }
            case 509: {
                this.performStateEntryAction_SubPopupPoSoundVolumeSoundTaDynState(n, bl);
                break;
            }
            case 45: {
                this.performStateEntryAction_SubHapticToneSetupDynState(n, bl);
                break;
            }
            case 54: {
                this.performStateEntryAction_SubPromptingSoundDynState(n, bl);
                break;
            }
            default: {
                return;
            }
        }
    }

    public void performStateExitAction(int n) {
        switch (this.subStatemachineId) {
            case 504: {
                this.performStateExitAction_SubPopupPoSoundAlertSoundSetupNotAccessibleDynState(n);
                break;
            }
            case 505: {
                this.performStateExitAction_SubPopupPoSoundVolumeSoundEntertainmentDynState(n);
                break;
            }
            case 506: {
                this.performStateExitAction_SubPopupPoSoundVolumeSoundNavDynState(n);
                break;
            }
            case 507: {
                this.performStateExitAction_SubPopupPoSoundVolumeSoundPhoneDynState(n);
                break;
            }
            case 508: {
                this.performStateExitAction_SubPopupPoSoundVolumeSoundSdsDynState(n);
                break;
            }
            case 509: {
                this.performStateExitAction_SubPopupPoSoundVolumeSoundTaDynState(n);
                break;
            }
            case 45: {
                this.performStateExitAction_SubHapticToneSetupDynState(n);
                break;
            }
            case 54: {
                this.performStateExitAction_SubPromptingSoundDynState(n);
                break;
            }
            default: {
                return;
            }
        }
    }

    public void performStateFocusGainedAction(int n) {
        switch (this.subStatemachineId) {
            default: 
        }
    }

    public void performStateFocusLostAction(int n) {
        switch (this.subStatemachineId) {
            default: 
        }
    }

    public boolean evalInternalTransitionGuard(int n) {
        switch (this.subStatemachineId) {
            case 505: {
                return this.evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundEntertainmentDynState(n);
            }
            case 506: {
                return this.evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundNavDynState(n);
            }
            case 507: {
                return this.evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundPhoneDynState(n);
            }
            case 508: {
                return this.evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundSdsDynState(n);
            }
            case 509: {
                return this.evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundTaDynState(n);
            }
            case 45: {
                return this.evalInternalTransitionGuard_SubHapticToneSetupDynState(n);
            }
        }
        return true;
    }

    public void performInternalTransitionAction(int n) {
        switch (this.subStatemachineId) {
            case 505: {
                this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundEntertainmentDynState(n);
                break;
            }
            case 506: {
                this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundNavDynState(n);
                break;
            }
            case 507: {
                this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundPhoneDynState(n);
                break;
            }
            case 508: {
                this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundSdsDynState(n);
                break;
            }
            case 509: {
                this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundTaDynState(n);
                break;
            }
            case 45: {
                this.performInternalTransitionAction_SubHapticToneSetupDynState(n);
                break;
            }
            default: {
                return;
            }
        }
    }

    public boolean evalTriggeredTransitionGuard(int n) {
        switch (this.subStatemachineId) {
            case 54: {
                return this.evalTriggeredTransitionGuard_SubPromptingSoundDynState(n);
            }
        }
        return true;
    }

    public void performTriggeredTransitionAction(int n) {
        switch (this.subStatemachineId) {
            case 45: {
                this.performTriggeredTransitionAction_SubHapticToneSetupDynState(n);
                break;
            }
            default: {
                return;
            }
        }
    }

    public boolean evalUntriggeredTransitionGuard(int n) {
        switch (this.subStatemachineId) {
            case 45: {
                return this.evalUntriggeredTransitionGuard_SubHapticToneSetupDynState(n);
            }
            case 54: {
                return this.evalUntriggeredTransitionGuard_SubPromptingSoundDynState(n);
            }
        }
        return true;
    }

    public void performUntriggeredTransitionAction(int n) {
        switch (this.subStatemachineId) {
            case 45: {
                this.performUntriggeredTransitionAction_SubHapticToneSetupDynState(n);
                break;
            }
            default: {
                return;
            }
        }
    }

    private void performStateEntryAction_SubPopupPoSoundAlertSoundSetupNotAccessibleDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 2: {
                this.enterPopupView("Psassna", 504, 2);
                break;
            }
        }
    }

    private void performStateExitAction_SubPopupPoSoundAlertSoundSetupNotAccessibleDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 2, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 2: {
                this.leavePopupView("Psassna");
                break;
            }
        }
    }

    private void performStateEntryAction_SubPopupPoSoundVolumeSoundEntertainmentDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 3: {
                this.enterPopupView("Psvse", 505, 3);
                break;
            }
        }
    }

    private void performStateExitAction_SubPopupPoSoundVolumeSoundEntertainmentDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 2, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 3: {
                this.leavePopupView("Psvse");
                break;
            }
        }
    }

    private boolean evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundEntertainmentDynState(int n) {
        switch (n - this.IT_OFFSET) {
            case 2: {
                return this.getInteger(28095) != 0;
            }
            case 3: {
                return this.getBoolean(27561);
            }
        }
        return true;
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundEntertainmentDynState(int n) {
        this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundEntertainmentDynState0(n);
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundEntertainmentDynState0(int n) {
        switch (n - this.IT_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 1: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 2: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001644);
                break;
            }
            case 3: {
                this.setInteger(49869, -1);
                this.setInteger(14308, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(58);
                break;
            }
            case 4: {
                this.setInteger(32207, 1);
                this.setBoolean(42906, true);
                this.setBoolean(15665, true);
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001690);
                break;
            }
            case 5: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 6: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 7: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
        }
    }

    private void performStateEntryAction_SubPopupPoSoundVolumeSoundNavDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 3: {
                this.enterPopupView("Psvsn", 506, 3);
                break;
            }
        }
    }

    private void performStateExitAction_SubPopupPoSoundVolumeSoundNavDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 2, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 3: {
                this.leavePopupView("Psvsn");
                break;
            }
        }
    }

    private boolean evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundNavDynState(int n) {
        switch (n - this.IT_OFFSET) {
            case 2: {
                return this.getInteger(28095) != 1;
            }
        }
        return true;
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundNavDynState(int n) {
        this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundNavDynState0(n);
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundNavDynState0(int n) {
        switch (n - this.IT_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 1: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 2: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001644);
                break;
            }
            case 3: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 4: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 5: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
        }
    }

    private void performStateEntryAction_SubPopupPoSoundVolumeSoundPhoneDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 3: {
                this.enterPopupView("Psvsp", 507, 3);
                break;
            }
        }
    }

    private void performStateExitAction_SubPopupPoSoundVolumeSoundPhoneDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 2, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 3: {
                this.leavePopupView("Psvsp");
                break;
            }
        }
    }

    private boolean evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundPhoneDynState(int n) {
        switch (n - this.IT_OFFSET) {
            case 2: {
                return this.getInteger(28095) != 2;
            }
        }
        return true;
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundPhoneDynState(int n) {
        this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundPhoneDynState0(n);
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundPhoneDynState0(int n) {
        switch (n - this.IT_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 1: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 2: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001644);
                break;
            }
            case 3: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 4: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 5: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
        }
    }

    private void performStateEntryAction_SubPopupPoSoundVolumeSoundSdsDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 3: {
                this.enterPopupView("Psvss", 508, 3);
                break;
            }
        }
    }

    private void performStateExitAction_SubPopupPoSoundVolumeSoundSdsDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 2, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 3: {
                this.leavePopupView("Psvss");
                break;
            }
        }
    }

    private boolean evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundSdsDynState(int n) {
        switch (n - this.IT_OFFSET) {
            case 2: {
                return this.getInteger(28095) != 4;
            }
        }
        return true;
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundSdsDynState(int n) {
        this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundSdsDynState0(n);
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundSdsDynState0(int n) {
        switch (n - this.IT_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 1: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 2: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001644);
                break;
            }
            case 3: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 4: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 5: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
        }
    }

    private void performStateEntryAction_SubPopupPoSoundVolumeSoundTaDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 3: {
                this.enterPopupView("Psvst", 509, 3);
                break;
            }
        }
    }

    private void performStateExitAction_SubPopupPoSoundVolumeSoundTaDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 2, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 3: {
                this.leavePopupView("Psvst");
                break;
            }
        }
    }

    private boolean evalInternalTransitionGuard_SubPopupPoSoundVolumeSoundTaDynState(int n) {
        switch (n - this.IT_OFFSET) {
            case 2: {
                return this.getInteger(28095) != 3;
            }
        }
        return true;
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundTaDynState(int n) {
        this.performInternalTransitionAction_SubPopupPoSoundVolumeSoundTaDynState0(n);
    }

    private void performInternalTransitionAction_SubPopupPoSoundVolumeSoundTaDynState0(int n) {
        switch (n - this.IT_OFFSET) {
            case 0: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 1: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 2: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001644);
                break;
            }
            case 3: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 4: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
            case 5: {
                SoundActivity.fireDynamicStateEvent(this.topStatemachine.getId(), 3, this.topStatemachine.getPopupInfoId());
                break;
            }
        }
    }

    private void performStateEntryAction_SubHapticToneSetupDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 0: {
                this.setInteger(68080, 2);
                break;
            }
            case 8: {
                if (this.getBoolean(15665)) {
                    this.setBoolean(71740, false);
                }
                if (!this.getBoolean(15665)) {
                    this.setBoolean(71740, true);
                }
                this.setBoolean(15665, false);
                this.setBoolean(26116, true);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001780);
                this.setInteger(68080, 3);
                if (this.getBoolean(15665)) {
                    this.setInteger(75955, 1234001675);
                }
                this.setInteger(60759, SkinDataPool.getInteger(126));
                break;
            }
            case 11: {
                this.setBoolean(60755, false);
                this.setBoolean(41065, false);
                break;
            }
            case 13: {
                this.setInteger(38835, this.getLicValue(3529, 1, 0, 0));
                this.setInteger(75291, this.getLicValue(3529, 0, 0, 0));
                this.showView("Tssbf", bl, 121);
                break;
            }
            case 16: {
                if (this.getInteger(49083) != 1) {
                    this.setBoolean(43581, false);
                }
                if (this.getInteger(49083) == 1) {
                    this.setBoolean(43581, true);
                }
                if (this.getBoolean(32586) && this.getInteger(49083) == 1) {
                    this.setBoolean(67671, true);
                }
                if (!this.getBoolean(32586)) {
                    this.setBoolean(67671, false);
                }
                if (this.getBoolean(32586) && this.getInteger(49083) == 1) {
                    this.setBoolean(34195, true);
                }
                if (!this.getBoolean(32586)) {
                    this.setBoolean(34195, false);
                }
                this.setInteger(29079, -1);
                this.setBoolean(11087, true);
                this.setBoolean(51854, true);
                this.showView("Tsmv", bl, 121);
                break;
            }
            case 17: {
                this.setBoolean(27561, true);
                this.setInteger(32207, 0);
                if (!this.getBoolean(42906)) {
                    this.setInteger(49869, -1);
                    this.setInteger(14308, -1);
                    this.setInteger(57692, -1);
                    this.handleGlobalAction(59);
                }
                if (this.getBoolean(42906)) {
                    this.setInteger(49869, -1);
                    this.setInteger(14308, -1);
                    this.setInteger(57692, -1);
                    this.setBoolean(11087, true);
                    this.setInteger(22223, 0);
                    this.setInteger(29079, -1);
                    this.setInteger(61201, 12);
                    EventGeneric eventGeneric = SoundActivity.newEvent();
                    eventGeneric.setInt(0, this.getInteger(61201));
                    this.triggerObserver(1073743083, eventGeneric);
                }
                this.showView("Tsm_3BE1", bl, 121);
                break;
            }
            case 18: {
                this.setBoolean(10948, false);
                this.setBoolean(22151, false);
                this.setBoolean(73481, false);
                this.setBoolean(10041, false);
                this.showView("Tsds", bl, 121);
                break;
            }
            case 19: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001893);
                break;
            }
            case 20: {
                this.setInteger(68080, 2);
                break;
            }
        }
    }

    private void performStateExitAction_SubHapticToneSetupDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 0: {
                this.setInteger(68080, 0);
                break;
            }
            case 8: {
                this.setInteger(58949, 0);
                this.setInteger(32207, 0);
                this.setBoolean(26116, false);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001799);
                this.setInteger(60759, SkinDataPool.getInteger(124));
                break;
            }
            case 13: {
                this.hideView("Tssbf");
                break;
            }
            case 16: {
                this.hideView("Tsmv");
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                this.setBoolean(11087, false);
                this.setInteger(29079, -1);
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setBoolean(51854, false);
                break;
            }
            case 17: {
                this.hideView("Tsm_3BE1");
                this.setBoolean(27561, false);
                this.setInteger(49869, -1);
                this.setInteger(14308, -1);
                this.setInteger(57692, -1);
                this.setBoolean(42906, false);
                this.handleGlobalAction(59);
                break;
            }
            case 18: {
                this.hideView("Tsds");
                break;
            }
        }
    }

    private boolean evalInternalTransitionGuard_SubHapticToneSetupDynState(int n) {
        switch (n - this.IT_OFFSET) {
            case 5: {
                return this.getInteger(49083) == 1;
            }
            case 23: {
                return this.getLicValue(3529, 0, 0, 0) < this.getLicValue(1514, 0, 0, 0);
            }
            case 24: {
                return this.getLicValue(3529, 0, 0, 0) > this.getLicValue(1514, 1, 0, 0);
            }
            case 25: {
                return this.getLicValue(3529, 1, 0, 0) < this.getLicValue(1517, 0, 0, 0);
            }
            case 26: {
                return this.getInteger(38835) > this.getLicValue(1517, 1, 0, 0);
            }
            case 34: {
                return this.getInteger(58949) != 35;
            }
            case 35: {
                return this.getInteger(58949) == 35;
            }
            case 37: {
                return SoundActivity.evListItemActionIndex() == 1 && this.getInteger(29079) != 1;
            }
            case 38: {
                return SoundActivity.evListItemActionIndex() == 1 && this.getInteger(29079) == 1;
            }
            case 39: {
                return SoundActivity.evListItemActionIndex() == 2 && this.getInteger(29079) != 2;
            }
            case 40: {
                return SoundActivity.evListItemActionIndex() == 2 && this.getInteger(29079) == 2;
            }
            case 41: {
                return SoundActivity.evListItemActionIndex() == 3 && this.getInteger(29079) != 3;
            }
            case 42: {
                return SoundActivity.evListItemActionIndex() == 3 && this.getInteger(29079) == 3;
            }
            case 43: {
                return SoundActivity.evListItemActionIndex() == 4 && this.getInteger(29079) != 4;
            }
            case 44: {
                return SoundActivity.evListItemActionIndex() == 4 && this.getInteger(29079) == 4;
            }
            case 45: {
                return SoundActivity.evListItemActionIndex() == 5 && this.getInteger(29079) != 5;
            }
            case 46: {
                return SoundActivity.evListItemActionIndex() == 5 && this.getInteger(29079) == 5;
            }
            case 47: {
                return SoundActivity.evListItemActionIndex() == 0 && this.getInteger(29079) != 0;
            }
            case 48: {
                return SoundActivity.evListItemActionIndex() == 0 && this.getInteger(29079) == 0;
            }
            case 49: {
                return this.getInteger(71849) != -1;
            }
            case 50: {
                return this.getInteger(71849) == -1;
            }
            case 51: {
                return this.getInteger(32305) != -1;
            }
            case 52: {
                return this.getInteger(32305) == -1;
            }
            case 53: {
                return this.getInteger(29079) == 1;
            }
            case 54: {
                return this.getInteger(29079) == 2;
            }
            case 55: {
                return this.getInteger(29079) == 3;
            }
            case 56: {
                return this.getInteger(29079) == 4;
            }
            case 57: {
                return this.getInteger(29079) == 5;
            }
            case 58: {
                return this.getInteger(29079) == 0;
            }
            case 68: {
                return this.getBoolean(32586) && (this.getInteger(49083) == 1 || this.getInteger(49083) == 5);
            }
            case 69: {
                return !this.getBoolean(32586);
            }
            case 74: {
                return this.getInteger(58949) == 81;
            }
            case 75: {
                return this.getInteger(58949) == 80;
            }
            case 76: {
                return this.getInteger(58949) == 20;
            }
            case 77: {
                return this.getInteger(58949) == 21;
            }
            case 78: {
                return this.getInteger(58949) == this.getInteger(34133);
            }
            case 79: {
                return this.getInteger(58949) == 10;
            }
            case 80: {
                return this.getInteger(32207) == 1;
            }
            case 81: {
                return this.getInteger(32207) == 1;
            }
            case 82: {
                return this.getInteger(29842) == 13 || this.getInteger(32207) == 3;
            }
            case 86: {
                return this.getInteger(49869) == -1;
            }
            case 87: {
                return this.getInteger(49869) != -1;
            }
            case 88: {
                return this.getInteger(57692) == -1;
            }
            case 89: {
                return this.getInteger(57692) != -1;
            }
            case 102: {
                return this.getInteger(14308) != -1;
            }
            case 103: {
                return this.getInteger(14308) == -1;
            }
            case 105: {
                return !this.getBoolean(32586);
            }
            case 107: {
                return this.getInteger(22223) == -1;
            }
            case 108: {
                return this.getInteger(22223) != -1;
            }
        }
        return true;
    }

    private void performInternalTransitionAction_SubHapticToneSetupDynState(int n) {
        this.performInternalTransitionAction_SubHapticToneSetupDynState000(n);
    }

    private void performInternalTransitionAction_SubHapticToneSetupDynState000(int n) {
        switch (n - this.IT_OFFSET) {
            case 0: {
                this.setInteger(40733, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(40733));
                this.triggerObserver(1073743177, eventGeneric);
                break;
            }
            case 1: {
                this.setInteger(40733, 1);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(40733));
                this.triggerObserver(1073743177, eventGeneric);
                break;
            }
            case 2: {
                this.setInteger(40733, 2);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(40733));
                this.triggerObserver(1073743177, eventGeneric);
                break;
            }
            case 3: {
                this.setInteger(40733, 4);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(40733));
                this.triggerObserver(1073743177, eventGeneric);
                break;
            }
            case 4: {
                this.setInteger(40733, 3);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(40733));
                this.triggerObserver(1073743177, eventGeneric);
                if (this.getInteger(49083) == 2 && this.getBoolean(60474)) {
                    SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001891);
                }
                if (this.getInteger(49083) == 2 && this.getBoolean(10548)) {
                    SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001889);
                }
                if (this.getInteger(49083) != 2 || !this.getBoolean(21919)) break;
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003607);
                break;
            }
            case 5: {
                this.triggerObserver(1073743098);
                break;
            }
            case 6: {
                this.triggerObserver(1073743102);
                break;
            }
            case 7: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001675);
                break;
            }
            case 8: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001673);
                break;
            }
            case 9: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001692);
                break;
            }
            case 10: {
                break;
            }
            case 11: {
                this.setInteger(60759, SkinDataPool.getInteger(126));
                break;
            }
            case 12: {
                this.setInteger(60759, SkinDataPool.getInteger(124));
                break;
            }
            case 13: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 14: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 15: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 16: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 17: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 18: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 19: {
                this.setBoolean(41065, false);
                this.setInteger(36598, SoundActivity.evPointX());
                this.setInteger(36580, SoundActivity.evPointY());
                this.setInteger(75291, SoundActivity.evPointGestureParam1());
                this.setInteger(38835, SoundActivity.evPointGestureParam2());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003555);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003554);
                break;
            }
            case 21: {
                this.setBoolean(41065, true);
                this.setInteger(36598, SoundActivity.evPointX());
                this.setInteger(36580, SoundActivity.evPointY());
                this.setInteger(75291, SoundActivity.evPointGestureParam1());
                this.setInteger(38835, SoundActivity.evPointGestureParam2());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                break;
            }
            case 22: {
                this.setBoolean(41065, false);
                break;
            }
            case 23: {
                this.setBoolean(60755, true);
                this.setBoolean(41065, false);
                this.setInteger(75291, this.getInteger(75291) + 1);
                this.setInteger(38835, this.getLicValue(3529, 1, 0, 0));
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                break;
            }
            case 24: {
                this.setBoolean(60755, true);
                this.setBoolean(41065, false);
                this.setInteger(75291, this.getInteger(75291) - 1);
                this.setInteger(38835, this.getLicValue(3529, 1, 0, 0));
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                break;
            }
            case 25: {
                this.setBoolean(60755, true);
                this.setBoolean(41065, false);
                this.setInteger(75291, this.getLicValue(3529, 0, 0, 0));
                this.setInteger(38835, this.getInteger(38835) + 1);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                break;
            }
            case 26: {
                this.setBoolean(60755, true);
                this.setBoolean(41065, false);
                this.setInteger(75291, this.getLicValue(3529, 0, 0, 0));
                this.setInteger(38835, this.getInteger(38835) - 1);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                break;
            }
            case 27: {
                this.setBoolean(60755, true);
                this.setBoolean(41065, false);
                this.setInteger(75291, 0);
                this.setInteger(38835, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                break;
            }
            case 28: {
                this.setBoolean(41065, false);
                this.setBoolean(60755, false);
                this.setInteger(38835, this.getLicValue(3529, 1, 0, 0));
                this.setInteger(75291, this.getLicValue(3529, 0, 0, 0));
                break;
            }
            case 29: {
                this.setBoolean(41065, false);
                this.setInteger(46498, SoundActivity.evListItemActionIndex());
                this.setInteger(16606, 2);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(46498));
                this.triggerObserver(1073744486, eventGeneric);
                break;
            }
            case 30: {
                this.setInteger(16606, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(16606));
                this.triggerObserver(1073744223, eventGeneric);
                break;
            }
            case 31: {
                this.setInteger(16606, 1);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(16606));
                this.triggerObserver(1073744223, eventGeneric);
                break;
            }
            case 32: {
                this.setInteger(16606, 3);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(16606));
                this.triggerObserver(1073744223, eventGeneric);
                break;
            }
            case 33: {
                this.setInteger(16606, 2);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(16606));
                this.triggerObserver(1073744223, eventGeneric);
                break;
            }
            case 34: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001236);
                break;
            }
            case 35: {
                this.setInteger(56297, 3);
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001683);
                break;
            }
            case 36: {
                this.setInteger(29079, -1);
                this.setInteger(71849, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 37: {
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(29079, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 3);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 38: {
                this.setInteger(29079, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 39: {
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(29079, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 1);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 40: {
                this.setInteger(29079, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 41: {
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(29079, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 5);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 42: {
                this.setInteger(29079, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 43: {
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(29079, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 4);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 44: {
                this.setInteger(29079, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 45: {
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(29079, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 46: {
                this.setInteger(29079, -1);
                break;
            }
            case 47: {
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(29079, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 12);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 48: {
                this.setInteger(29079, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 49: {
                this.setInteger(71849, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 50: {
                this.setInteger(29079, -1);
                this.setInteger(32305, -1);
                this.setInteger(71849, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 8);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 51: {
                this.setInteger(32305, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 52: {
                this.setInteger(29079, -1);
                this.setInteger(71849, -1);
                this.setInteger(32305, SoundActivity.evListItemActionIndex());
                this.setInteger(61201, 11);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 53: {
                this.setInteger(32082, 3);
                this.setInteger(19413, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(32082));
                eventGeneric.setInt(1, this.getInteger(19413));
                this.triggerObserver(0x40000504, eventGeneric);
                break;
            }
            case 54: {
                this.setInteger(32082, 1);
                this.setInteger(19413, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(32082));
                eventGeneric.setInt(1, this.getInteger(19413));
                this.triggerObserver(0x40000504, eventGeneric);
                break;
            }
            case 55: {
                this.setInteger(32082, 5);
                this.setInteger(19413, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(32082));
                eventGeneric.setInt(1, this.getInteger(19413));
                this.triggerObserver(0x40000504, eventGeneric);
                break;
            }
            case 56: {
                this.setInteger(32082, 4);
                this.setInteger(19413, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(32082));
                eventGeneric.setInt(1, this.getInteger(19413));
                this.triggerObserver(0x40000504, eventGeneric);
                break;
            }
            case 57: {
                this.setInteger(23280, 6);
                this.setInteger(13393, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                break;
            }
            case 58: {
                this.setInteger(32082, 9);
                this.setInteger(19413, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(32082));
                eventGeneric.setInt(1, this.getInteger(19413));
                this.triggerObserver(0x40000504, eventGeneric);
                break;
            }
            case 59: {
                this.setInteger(18169, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(18169));
                this.triggerObserver(1073744897, eventGeneric);
                break;
            }
            case 60: {
                this.setInteger(25285, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(25285));
                this.triggerObserver(1075541836, eventGeneric);
                break;
            }
            case 61: {
                this.setBoolean(43581, true);
                this.setBoolean(67671, true);
                this.setBoolean(34195, true);
                break;
            }
            case 62: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.setBoolean(43581, false);
                this.setInteger(29079, -1);
                this.setBoolean(67671, false);
                this.setInteger(71849, -1);
                this.setBoolean(34195, false);
                this.setInteger(32305, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 63: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.setBoolean(43581, false);
                this.setInteger(29079, -1);
                this.setBoolean(67671, false);
                this.setInteger(71849, -1);
                this.setBoolean(34195, false);
                this.setInteger(32305, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 64: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.setBoolean(43581, false);
                this.setInteger(29079, -1);
                this.setBoolean(67671, false);
                this.setInteger(71849, -1);
                this.setBoolean(34195, false);
                this.setInteger(32305, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 65: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.setBoolean(43581, false);
                this.setInteger(29079, -1);
                this.setBoolean(67671, false);
                this.setInteger(71849, -1);
                this.setBoolean(34195, false);
                this.setInteger(32305, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 66: {
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 67: {
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 68: {
                this.setBoolean(43581, true);
                this.setBoolean(67671, true);
                this.setBoolean(34195, true);
                break;
            }
            case 69: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.setBoolean(43581, false);
                this.setBoolean(67671, false);
                this.setBoolean(34195, false);
                this.setInteger(29079, -1);
                this.setInteger(32305, -1);
                this.setInteger(71849, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 70: {
                this.setInteger(29079, -1);
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 71: {
                this.setInteger(29079, -1);
                this.setInteger(71849, -1);
                this.setInteger(32305, -1);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 72: {
                this.setInteger(53585, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(53585));
                this.triggerObserver(1075541832, eventGeneric);
                break;
            }
            case 73: {
                this.setInteger(68499, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(68499));
                this.triggerObserver(1075541831, eventGeneric);
                break;
            }
            case 74: {
                break;
            }
            case 75: {
                break;
            }
            case 76: {
                this.setInteger(69386, 1);
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001673);
                break;
            }
            case 77: {
                this.setInteger(69386, 2);
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001673);
                break;
            }
            case 78: {
                this.setInteger(22809, 1);
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001692);
                break;
            }
            case 79: {
                this.setInteger(22809, 3);
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001692);
                break;
            }
            case 80: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001694);
                break;
            }
            case 81: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001694);
                break;
            }
            case 82: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234001672);
                this.setInteger(29842, 0);
                this.setInteger(32207, 0);
                break;
            }
            case 83: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001347);
                break;
            }
            case 84: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001337);
                break;
            }
            case 85: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234001333);
                break;
            }
            case 86: {
                this.setInteger(49869, 0);
                this.setInteger(57692, -1);
                this.setInteger(14308, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 87: {
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.setInteger(14308, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 88: {
                this.setInteger(49869, -1);
                this.setInteger(57692, 0);
                this.setInteger(14308, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 89: {
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.setInteger(14308, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 90: {
                if (!this.getBoolean(36708)) {
                    this.setInteger(70488, 0);
                }
                if (this.getBoolean(36708)) {
                    this.setInteger(70488, 1);
                }
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(70488));
                this.triggerObserver(1073743082, eventGeneric);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 91: {
                this.setInteger(10845, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(10845));
                this.triggerObserver(1073743958, eventGeneric);
                break;
            }
            case 92: {
                this.setInteger(10667, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(10667));
                this.triggerObserver(1075541838, eventGeneric);
                break;
            }
            case 93: {
                this.triggerObserver(1073743106);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 94: {
                this.setInteger(75291, SoundActivity.evIntegerValueValue());
                this.setInteger(38835, this.getLicValue(3529, 1, 0, 0));
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(75291));
                eventGeneric.setInt(1, this.getInteger(38835));
                this.triggerObserver(1073744349, eventGeneric);
                break;
            }
            case 95: {
                this.setInteger(23280, 7);
                this.setInteger(13393, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                break;
            }
            case 96: {
                if (!this.getBoolean(67402)) {
                    this.setInteger(15736, 0);
                }
                if (this.getBoolean(67402)) {
                    this.setInteger(15736, 1);
                }
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(15736));
                this.triggerObserver(1075541835, eventGeneric);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 97: {
                if (!this.getBoolean(53833)) {
                    this.setInteger(48483, 0);
                }
                if (this.getBoolean(53833)) {
                    this.setInteger(48483, 1);
                }
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(48483));
                this.triggerObserver(1075541825, eventGeneric);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 98: {
                this.setInteger(65337, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(65337));
                this.triggerObserver(1075541828, eventGeneric);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 99: {
                this.setInteger(29438, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(29438));
                this.triggerObserver(1075541829, eventGeneric);
                break;
            }
            case 100: {
                this.setInteger(56774, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(56774));
                this.triggerObserver(1075541827, eventGeneric);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 101: {
                this.setInteger(23280, 8);
                this.setInteger(13393, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                break;
            }
            case 102: {
                this.setInteger(14308, -1);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 103: {
                this.setInteger(14308, 0);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 104: {
                this.setInteger(49869, -1);
                this.setInteger(14308, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 105: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.setInteger(14308, -1);
                this.setInteger(22223, -1);
                this.setInteger(29079, -1);
                this.setBoolean(11087, false);
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 106: {
                this.triggerObserver(1075541837);
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 107: {
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.setInteger(14308, -1);
                this.handleGlobalAction(58);
                break;
            }
            case 108: {
                this.setInteger(49869, -1);
                this.setInteger(57692, -1);
                this.setInteger(14308, -1);
                this.handleGlobalAction(59);
                break;
            }
            case 109: {
                if (this.getInteger(29079) != 0) {
                    this.setInteger(29079, 0);
                }
                this.setInteger(32082, 9);
                this.setInteger(19413, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(32082));
                eventGeneric.setInt(1, this.getInteger(19413));
                this.triggerObserver(0x40000504, eventGeneric);
                break;
            }
            case 110: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.handleGlobalAction(59);
                break;
            }
            case 111: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.handleGlobalAction(59);
                break;
            }
            case 112: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.handleGlobalAction(59);
                break;
            }
            case 113: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234003631);
                this.handleGlobalAction(59);
                break;
            }
            case 114: {
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 115: {
                this.setInteger(61201, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(61201));
                this.triggerObserver(1073743083, eventGeneric);
                break;
            }
            case 116: {
                this.setInteger(23280, 3);
                this.setInteger(13393, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 117: {
                this.setInteger(23280, 2);
                this.setInteger(13393, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 118: {
                this.setInteger(23280, 1);
                this.setInteger(13393, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 119: {
                this.setInteger(23280, 7);
                this.setInteger(13393, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 120: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 121: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 122: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 123: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 124: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 125: {
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003175);
                break;
            }
            case 126: {
                this.setInteger(23280, 3);
                this.setInteger(13393, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(23280, 2);
                this.setInteger(13393, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(23280, 1);
                this.setInteger(13393, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(23280, 7);
                this.setInteger(13393, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(33809, 0);
                this.setInteger(69438, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(33809));
                eventGeneric.setInt(1, this.getInteger(69438));
                this.triggerObserver(1073743094, eventGeneric);
                this.setInteger(33809, 1);
                this.setInteger(69438, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(33809));
                eventGeneric.setInt(1, this.getInteger(69438));
                this.triggerObserver(1073743094, eventGeneric);
                this.setInteger(33809, 2);
                this.setInteger(69438, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(33809));
                eventGeneric.setInt(1, this.getInteger(69438));
                this.triggerObserver(1073743094, eventGeneric);
                this.setInteger(33809, 3);
                this.setInteger(69438, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(33809));
                eventGeneric.setInt(1, this.getInteger(69438));
                this.triggerObserver(1073743094, eventGeneric);
                this.setInteger(33809, 4);
                this.setInteger(69438, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(33809));
                eventGeneric.setInt(1, this.getInteger(69438));
                this.triggerObserver(1073743094, eventGeneric);
                break;
            }
            case 127: {
                this.setInteger(23280, 3);
                this.setInteger(13393, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(23280, 2);
                this.setInteger(13393, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(23280, 1);
                this.setInteger(13393, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(23280, 7);
                this.setInteger(13393, 0);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(23280));
                eventGeneric.setInt(1, this.getInteger(13393));
                this.triggerObserver(1073743107, eventGeneric);
                this.setInteger(29128, 1);
                eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(29128));
                this.triggerObserver(1073744459, eventGeneric);
                break;
            }
            case 128: {
                this.setInteger(69397, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(69397));
                this.triggerObserver(1073744222, eventGeneric);
                break;
            }
            case 129: {
                this.setInteger(69397, 2);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(69397));
                this.triggerObserver(1073744222, eventGeneric);
                break;
            }
            case 130: {
                this.setInteger(69397, 1);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(69397));
                this.triggerObserver(1073744222, eventGeneric);
                break;
            }
            case 131: {
                this.setInteger(69397, 3);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(69397));
                this.triggerObserver(1073744222, eventGeneric);
                break;
            }
            case 132: {
                this.setInteger(29128, SoundActivity.evListItemActionIndex());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(29128));
                this.triggerObserver(1073744459, eventGeneric);
                break;
            }
            case 133: {
                this.setInteger(44940, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(44940));
                this.triggerObserver(1075541834, eventGeneric);
                break;
            }
            case 134: {
                this.setInteger(44940, 3);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(44940));
                this.triggerObserver(1075541834, eventGeneric);
                break;
            }
            case 135: {
                this.setInteger(44940, 2);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(44940));
                this.triggerObserver(1075541834, eventGeneric);
                break;
            }
            case 136: {
                this.setInteger(44940, 1);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(44940));
                this.triggerObserver(1075541834, eventGeneric);
                break;
            }
            case 137: {
                this.setInteger(63642, SoundActivity.evListItemActionIndex());
                this.setBoolean(66857, true);
                break;
            }
            case 138: {
                this.setInteger(33809, this.getInteger(63642));
                this.setInteger(69438, SoundActivity.evIntegerValueValue());
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(33809));
                eventGeneric.setInt(1, this.getInteger(69438));
                this.triggerObserver(1073743094, eventGeneric);
                break;
            }
            case 139: {
                this.setBoolean(10948, true);
                this.setBoolean(22151, false);
                this.setBoolean(73481, false);
                this.setBoolean(10041, false);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 140: {
                this.setBoolean(10948, false);
                this.setBoolean(22151, true);
                this.setBoolean(73481, false);
                this.setBoolean(10041, false);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 141: {
                this.setBoolean(10948, false);
                this.setBoolean(22151, false);
                this.setBoolean(73481, true);
                this.setBoolean(10041, false);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 142: {
                this.setBoolean(10948, false);
                this.setBoolean(22151, false);
                this.setBoolean(73481, false);
                this.setBoolean(10041, true);
                SoundActivity.fireHMIEvent(this.fromMe(), this.meSelf(), 1234003560);
                break;
            }
            case 143: {
                this.setInteger(29128, 0);
                EventGeneric eventGeneric = SoundActivity.newEvent();
                eventGeneric.setInt(0, this.getInteger(29128));
                this.triggerObserver(1073744459, eventGeneric);
                break;
            }
            case 144: {
                this.setBoolean(10948, false);
                this.setBoolean(22151, false);
                this.setBoolean(73481, false);
                this.setBoolean(10041, false);
                break;
            }
        }
    }

    private void performTriggeredTransitionAction_SubHapticToneSetupDynState(int n) {
        this.performTriggeredTransitionAction_SubHapticToneSetupDynState0(n);
    }

    private void performTriggeredTransitionAction_SubHapticToneSetupDynState0(int n) {
        switch (n - this.TT_OFFSET) {
            case 1: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000012);
                break;
            }
            case 4: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000012);
                break;
            }
            case 5: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000012);
                break;
            }
            case 6: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000011);
                break;
            }
            case 7: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000011);
                break;
            }
            case 8: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000011);
                break;
            }
            case 9: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000011);
                break;
            }
            case 10: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000012);
                break;
            }
        }
    }

    private boolean evalUntriggeredTransitionGuard_SubHapticToneSetupDynState(int n) {
        switch (n - this.UT_OFFSET) {
            case 6: {
                return this.getBoolean(19518);
            }
            case 7: {
                return this.getInteger(29842) == 4 || this.getInteger(32207) == 2;
            }
            case 8: {
                return this.getInteger(32207) == 1;
            }
        }
        return true;
    }

    private void performUntriggeredTransitionAction_SubHapticToneSetupDynState(int n) {
        switch (n - this.UT_OFFSET) {
            case 7: {
                SoundActivity.fireHMIEvent(ANY, BROADCAST, 1234000011);
                break;
            }
        }
    }

    private void performStateEntryAction_SubPromptingSoundDynState(int n, boolean bl) {
        switch (n - this.S_OFFSET) {
            case 2: {
                SoundActivity.changeSdFeatureCollection(this.topStatemachine.getSpeechIndex(), this.topStatemachine.getSpeechClientId());
                break;
            }
            case 3: {
                SoundActivity.pushSdFeatureCollection(this.topStatemachine.getSpeechIndex(), 2);
                break;
            }
            case 8: {
                SoundActivity.pushSdFeatureCollection(this.topStatemachine.getSpeechIndex(), 0);
                SoundActivity.changeSdFeatureCollection(this.topStatemachine.getSpeechIndex(), this.topStatemachine.getSpeechClientId());
                break;
            }
            case 9: {
                SoundActivity.pushSdFeatureCollection(this.topStatemachine.getSpeechIndex(), 1);
                SoundActivity.changeSdFeatureCollection(this.topStatemachine.getSpeechIndex(), this.topStatemachine.getSpeechClientId());
                break;
            }
            case 10: {
                SoundActivity.changeSdFeatureCollection(this.topStatemachine.getSpeechIndex(), this.topStatemachine.getSpeechClientId());
                break;
            }
        }
    }

    private void performStateExitAction_SubPromptingSoundDynState(int n) {
        switch (n - this.S_OFFSET) {
            case 3: {
                SoundActivity.popSdFeatureCollection(this.topStatemachine.getSpeechIndex());
                break;
            }
            case 8: {
                SoundActivity.popSdFeatureCollection(this.topStatemachine.getSpeechIndex());
                break;
            }
            case 9: {
                SoundActivity.popSdFeatureCollection(this.topStatemachine.getSpeechIndex());
                break;
            }
        }
    }

    private boolean evalTriggeredTransitionGuard_SubPromptingSoundDynState(int n) {
        switch (n - this.TT_OFFSET) {
            case 1: {
                return this.getBoolean(11087) && this.getInteger(29079) != -1 && this.getBoolean(40971) && this.getBoolean(10059);
            }
            case 2: {
                return this.getBoolean(11087) && this.getInteger(30934) > this.getLicValue(1524, 0, 0, 0) && (this.getInteger(32305) != -1 || this.getInteger(29079) != -1);
            }
            case 3: {
                return this.getBoolean(11087) && this.getInteger(32305) != -1;
            }
        }
        return true;
    }

    private boolean evalUntriggeredTransitionGuard_SubPromptingSoundDynState(int n) {
        switch (n - this.UT_OFFSET) {
            case 2: {
                return this.getInteger(61201) == 5;
            }
        }
        return true;
    }
}
