/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.vw.mib.asl.internal.list.ASLList
 *  de.vw.mib.asl.internal.list.ASLListFactory
 *  de.vw.mib.asl.internal.list.ItemTransformer
 *  de.vw.mib.asl.internal.list.impl.GenericASLList
 *  de.vw.mib.asl.internal.registry.ASLDevice
 *  de.vw.mib.asl.internal.registry.ASLListRegistry
 *  de.vw.mib.asl.internal.registry.impl.ASLDeviceAdapter
 *  de.vw.mib.asl.internal.util.ListColumnsUtil
 *  de.vw.mib.collections.ints.IntObjectOptHashMap
 *  de.vw.mib.genericevents.ServiceRegister
 */
package generated.de.vw.mib.asl.internal.sound;

import de.vw.mib.asl.internal.list.ASLList;
import de.vw.mib.asl.internal.list.ASLListFactory;
import de.vw.mib.asl.internal.list.ItemTransformer;
import de.vw.mib.asl.internal.list.impl.GenericASLList;
import de.vw.mib.asl.internal.registry.ASLDevice;
import de.vw.mib.asl.internal.registry.ASLListRegistry;
import de.vw.mib.asl.internal.registry.impl.ASLDeviceAdapter;
import de.vw.mib.asl.internal.sound.transformer.SoundEQRoomSettingsBoolTransformer;
import de.vw.mib.asl.internal.sound.transformer.SoundEQRoomSettingsTransformer;
import de.vw.mib.asl.internal.sound.transformer.SoundEQSettingsBoolTransformer;
import de.vw.mib.asl.internal.sound.transformer.SoundEQSettingsTransformer;
import de.vw.mib.asl.internal.sound.transformer.SoundEqualizerBandTransformer;
import de.vw.mib.asl.internal.util.ListColumnsUtil;
import de.vw.mib.collections.ints.IntObjectOptHashMap;
import de.vw.mib.genericevents.ServiceRegister;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundBalanceFaderCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundBalanceFaderTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsBalanceLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsBalanceLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsBassLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsBassLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsCantonSurroundLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsCantonSurroundLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsFaderLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsFaderLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsGALALimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsGALALimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsMiddleLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsMiddleLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsSubwooferLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsSubwooferLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsTrebleLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundToneSettingsTrebleLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeAuxLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeAuxLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeBluetoothLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeBluetoothLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeEntertainmentLimitsCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeEntertainmentLimitsTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeEntertainmentLoweringLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeEntertainmentLoweringLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeICCLimitsCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeICCLimitsTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeNavEntLowLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeNavEntLowLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeNaviLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeNaviLimitPopupCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeNaviLimitPopupTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeNaviLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeOnVolumeSetupiLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeOnVolumeSetupiLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumePhoneLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumePhoneLimitPopupCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumePhoneLimitPopupTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumePhoneLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeRingtoneLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeRingtoneLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeSDSLimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeSDSLimitPopupCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeSDSLimitPopupTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeSDSLimitTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeTALimitCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeTALimitPopupCollector;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeTALimitPopupTransformer;
import generated.de.vw.mib.asl.internal.sound.transformer.SoundVolumeTALimitTransformer;

public final class ASLSoundDeviceImpl
extends ASLDeviceAdapter {
    private static final ASLSoundDeviceImpl INSTANCE = new ASLSoundDeviceImpl();
    private static final String DEVICE_NAME = "Sound";
    private final IntObjectOptHashMap listsMap = new IntObjectOptHashMap(30);
    private ASLListFactory listFactory;

    private ASLSoundDeviceImpl() {
    }

    public static ASLSoundDeviceImpl getInstance() {
        return INSTANCE;
    }

    public String getName() {
        return DEVICE_NAME;
    }

    public int getTargetId() {
        return 10106;
    }

    public int getASLDeviceComplianceLevel() {
        return 2;
    }

    public void registerASLLists(ASLListRegistry aSLListRegistry) {
        this.listFactory = aSLListRegistry.getASLListFactory();
        aSLListRegistry.registerASLDevice(3529, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1514, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1515, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1516, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1517, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1518, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1519, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1520, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1521, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1522, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1523, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1524, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1525, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1526, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1527, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1528, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1529, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1530, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1810035, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1531, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1532, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1533, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1534, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1535, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1810039, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1536, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1475, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1476, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1477, (ASLDevice)this);
        aSLListRegistry.registerASLDevice(1478, (ASLDevice)this);
    }

    public void registerASLServices(ServiceRegister serviceRegister) {
        serviceRegister.registerService(1075541836, 10106);
        serviceRegister.registerService(1073743082, 10106);
        serviceRegister.registerService(1075541825, 10106);
        serviceRegister.registerService(1075541830, 10106);
        serviceRegister.registerService(1075541835, 10106);
        serviceRegister.registerService(1073743083, 10106);
        serviceRegister.registerService(1073743084, 10106);
        serviceRegister.registerService(1073743085, 10106);
        serviceRegister.registerService(0x400004EE, 10106);
        serviceRegister.registerService(1073743087, 10106);
        serviceRegister.registerService(1075541834, 10106);
        serviceRegister.registerService(1073744222, 10106);
        serviceRegister.registerService(1073744223, 10106);
        serviceRegister.registerService(1075541824, 10106);
        serviceRegister.registerService(1075541827, 10106);
        serviceRegister.registerService(1075541828, 10106);
        serviceRegister.registerService(1075541829, 10106);
        serviceRegister.registerService(0x400004F0, 10106);
        serviceRegister.registerService(1073743089, 10106);
        serviceRegister.registerService(1073743090, 10106);
        serviceRegister.registerService(1073743091, 10106);
        serviceRegister.registerService(0x400004F4, 10106);
        serviceRegister.registerService(1073743093, 10106);
        serviceRegister.registerService(1073743846, 10106);
        serviceRegister.registerService(1073743094, 10106);
        serviceRegister.registerService(1073743095, 10106);
        serviceRegister.registerService(1073743096, 10106);
        serviceRegister.registerService(1073743097, 10106);
        serviceRegister.registerService(1073743098, 10106);
        serviceRegister.registerService(1073743099, 10106);
        serviceRegister.registerService(0x40000500, 10106);
        serviceRegister.registerService(1073743100, 10106);
        serviceRegister.registerService(0x400004FF, 10106);
        serviceRegister.registerService(1073743958, 10106);
        serviceRegister.registerService(1073743101, 10106);
        serviceRegister.registerService(1073743105, 10106);
        serviceRegister.registerService(1073743106, 10106);
        serviceRegister.registerService(1075541837, 10106);
        serviceRegister.registerService(1073743102, 10106);
        serviceRegister.registerService(1073744224, 10106);
        serviceRegister.registerService(1073744459, 10106);
        serviceRegister.registerService(1073744486, 10106);
        serviceRegister.registerService(1073744225, 10106);
        serviceRegister.registerService(1073743107, 10106);
        serviceRegister.registerService(1073744349, 10106);
        serviceRegister.registerService(0x40000504, 10106);
        serviceRegister.registerService(0x40000505, 10106);
        serviceRegister.registerService(1075541831, 10106);
        serviceRegister.registerService(1075541832, 10106);
        serviceRegister.registerService(1075541833, 10106);
        serviceRegister.registerService(1075541838, 10106);
    }

    public synchronized int[] getASLListColumns(int n) {
        int[] nArray;
        switch (n) {
            case 3529: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1514: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1515: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1516: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1517: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1518: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1519: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1520: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1521: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1522: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1523: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1524: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1525: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1526: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1527: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1528: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1529: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1530: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1810035: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1531: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1532: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1533: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1534: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1535: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1810039: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1536: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)2);
                break;
            }
            case 1475: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)1);
                break;
            }
            case 1476: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)1);
                break;
            }
            case 1477: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)1);
                break;
            }
            case 1478: {
                nArray = ListColumnsUtil.getSimpleIntArray((int)1);
                break;
            }
            default: {
                throw new IllegalArgumentException("Invalid list id for device Sound: " + n);
            }
        }
        return nArray;
    }

    public ASLList getASLList(int n) {
        return this.getGenericASLList(n);
    }

    public ASLList createASLList(ASLListFactory aSLListFactory, int n) {
        return ASLSoundDeviceImpl.createGenericASLList(aSLListFactory, n);
    }

    public synchronized GenericASLList getGenericASLList(int n) {
        GenericASLList genericASLList = (GenericASLList)this.listsMap.get(n);
        if (null != genericASLList) {
            return genericASLList;
        }
        genericASLList = ASLSoundDeviceImpl.createGenericASLList(this.listFactory, n);
        this.listsMap.put(n, (Object)genericASLList);
        return genericASLList;
    }

    private static GenericASLList createGenericASLList(ASLListFactory aSLListFactory, int n) {
        GenericASLList genericASLList;
        switch (n) {
            case 3529: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundBalanceFaderTransformer(), n, DEVICE_NAME, "BalanceFader");
                genericASLList.updateList((Object[])new SoundBalanceFaderCollector[]{new SoundBalanceFaderCollector()});
                break;
            }
            case 1514: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsBalanceLimitTransformer(), n, DEVICE_NAME, "ToneSettingsBalanceLimit");
                genericASLList.updateList((Object[])new SoundToneSettingsBalanceLimitCollector[]{new SoundToneSettingsBalanceLimitCollector()});
                break;
            }
            case 1515: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsCantonSurroundLimitTransformer(), n, DEVICE_NAME, "ToneSettingsCantonSurroundLimit");
                genericASLList.updateList((Object[])new SoundToneSettingsCantonSurroundLimitCollector[]{new SoundToneSettingsCantonSurroundLimitCollector()});
                break;
            }
            case 1516: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsBassLimitTransformer(), n, DEVICE_NAME, "ToneSettingsBassLimit");
                genericASLList.updateList((Object[])new SoundToneSettingsBassLimitCollector[]{new SoundToneSettingsBassLimitCollector()});
                break;
            }
            case 1517: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsFaderLimitTransformer(), n, DEVICE_NAME, "ToneSettingsFaderLimit");
                genericASLList.updateList((Object[])new SoundToneSettingsFaderLimitCollector[]{new SoundToneSettingsFaderLimitCollector()});
                break;
            }
            case 1518: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsGALALimitTransformer(), n, DEVICE_NAME, "ToneSettingsGALALimit");
                genericASLList.updateList((Object[])new SoundToneSettingsGALALimitCollector[]{new SoundToneSettingsGALALimitCollector()});
                break;
            }
            case 1519: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsMiddleLimitTransformer(), n, DEVICE_NAME, "ToneSettingsMiddleLimit");
                genericASLList.updateList((Object[])new SoundToneSettingsMiddleLimitCollector[]{new SoundToneSettingsMiddleLimitCollector()});
                break;
            }
            case 1520: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsSubwooferLimitTransformer(), n, DEVICE_NAME, "ToneSettingsSubwooferLimit");
                genericASLList.updateList((Object[])new SoundToneSettingsSubwooferLimitCollector[]{new SoundToneSettingsSubwooferLimitCollector()});
                break;
            }
            case 1521: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundToneSettingsTrebleLimitTransformer(), n, DEVICE_NAME, "ToneSettingsTrebleLimit");
                genericASLList.updateList((Object[])new SoundToneSettingsTrebleLimitCollector[]{new SoundToneSettingsTrebleLimitCollector()});
                break;
            }
            case 1522: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeEntertainmentLimitsTransformer(), n, DEVICE_NAME, "VolumeEntertainmentLimits");
                genericASLList.updateList((Object[])new SoundVolumeEntertainmentLimitsCollector[]{new SoundVolumeEntertainmentLimitsCollector()});
                break;
            }
            case 1523: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeEntertainmentLoweringLimitTransformer(), n, DEVICE_NAME, "VolumeEntertainmentLoweringLimit");
                genericASLList.updateList((Object[])new SoundVolumeEntertainmentLoweringLimitCollector[]{new SoundVolumeEntertainmentLoweringLimitCollector()});
                break;
            }
            case 1524: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeNaviLimitTransformer(), n, DEVICE_NAME, "VolumeNaviLimit");
                genericASLList.updateList((Object[])new SoundVolumeNaviLimitCollector[]{new SoundVolumeNaviLimitCollector()});
                break;
            }
            case 1525: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeNaviLimitPopupTransformer(), n, DEVICE_NAME, "VolumeNaviLimitPopup");
                genericASLList.updateList((Object[])new SoundVolumeNaviLimitPopupCollector[]{new SoundVolumeNaviLimitPopupCollector()});
                break;
            }
            case 1526: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeOnVolumeSetupiLimitTransformer(), n, DEVICE_NAME, "VolumeOnVolumeSetupiLimit");
                genericASLList.updateList((Object[])new SoundVolumeOnVolumeSetupiLimitCollector[]{new SoundVolumeOnVolumeSetupiLimitCollector()});
                break;
            }
            case 1527: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumePhoneLimitTransformer(), n, DEVICE_NAME, "VolumePhoneLimit");
                genericASLList.updateList((Object[])new SoundVolumePhoneLimitCollector[]{new SoundVolumePhoneLimitCollector()});
                break;
            }
            case 1528: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumePhoneLimitPopupTransformer(), n, DEVICE_NAME, "VolumePhoneLimitPopup");
                genericASLList.updateList((Object[])new SoundVolumePhoneLimitPopupCollector[]{new SoundVolumePhoneLimitPopupCollector()});
                break;
            }
            case 1529: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeRingtoneLimitTransformer(), n, DEVICE_NAME, "VolumeRingtoneLimit");
                genericASLList.updateList((Object[])new SoundVolumeRingtoneLimitCollector[]{new SoundVolumeRingtoneLimitCollector()});
                break;
            }
            case 1530: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeSDSLimitTransformer(), n, DEVICE_NAME, "VolumeSDSLimit");
                genericASLList.updateList((Object[])new SoundVolumeSDSLimitCollector[]{new SoundVolumeSDSLimitCollector()});
                break;
            }
            case 1810035: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeNavEntLowLimitTransformer(), n, DEVICE_NAME, "VolumeNavEntLowLimit");
                genericASLList.updateList((Object[])new SoundVolumeNavEntLowLimitCollector[]{new SoundVolumeNavEntLowLimitCollector()});
                break;
            }
            case 1531: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeSDSLimitPopupTransformer(), n, DEVICE_NAME, "VolumeSDSLimitPopup");
                genericASLList.updateList((Object[])new SoundVolumeSDSLimitPopupCollector[]{new SoundVolumeSDSLimitPopupCollector()});
                break;
            }
            case 1532: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeTALimitTransformer(), n, DEVICE_NAME, "VolumeTALimit");
                genericASLList.updateList((Object[])new SoundVolumeTALimitCollector[]{new SoundVolumeTALimitCollector()});
                break;
            }
            case 1533: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeTALimitPopupTransformer(), n, DEVICE_NAME, "VolumeTALimitPopup");
                genericASLList.updateList((Object[])new SoundVolumeTALimitPopupCollector[]{new SoundVolumeTALimitPopupCollector()});
                break;
            }
            case 1534: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeAuxLimitTransformer(), n, DEVICE_NAME, "VolumeAuxLimit");
                genericASLList.updateList((Object[])new SoundVolumeAuxLimitCollector[]{new SoundVolumeAuxLimitCollector()});
                break;
            }
            case 1535: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeBluetoothLimitTransformer(), n, DEVICE_NAME, "VolumeBluetoothLimit");
                genericASLList.updateList((Object[])new SoundVolumeBluetoothLimitCollector[]{new SoundVolumeBluetoothLimitCollector()});
                break;
            }
            case 1810039: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundVolumeICCLimitsTransformer(), n, DEVICE_NAME, "VolumeICCLimits");
                genericASLList.updateList((Object[])new SoundVolumeICCLimitsCollector[]{new SoundVolumeICCLimitsCollector()});
                break;
            }
            case 1536: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundEqualizerBandTransformer(), n, DEVICE_NAME, "EqualizerBand");
                break;
            }
            case 1475: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundEQRoomSettingsTransformer(), n, DEVICE_NAME, "EQRoomSettings");
                break;
            }
            case 1476: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundEQRoomSettingsBoolTransformer(), n, DEVICE_NAME, "EQRoomSettingsBool");
                break;
            }
            case 1477: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundEQSettingsTransformer(), n, DEVICE_NAME, "EQSettings");
                break;
            }
            case 1478: {
                genericASLList = aSLListFactory.createGenericASLList((ItemTransformer)new SoundEQSettingsBoolTransformer(), n, DEVICE_NAME, "EQSettingsBool");
                break;
            }
            default: {
                throw new IllegalArgumentException("Invalid list id for type GenericASLList and device Sound: " + n);
            }
        }
        return genericASLList;
    }
}
