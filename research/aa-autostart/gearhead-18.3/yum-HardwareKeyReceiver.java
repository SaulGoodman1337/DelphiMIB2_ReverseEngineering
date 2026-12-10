package defpackage;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.KeyEvent;
import androidx.car.app.model.Action;
import com.google.android.apps.auto.components.telecom.call.CarCall;
import com.google.android.gms.car.CarInfo;
import com.google.android.gms.car.display.CarDisplayId;
import j$.time.Instant;

/* compiled from: :com.google.android.projection.gearhead@183165004@18.3.165004-release.daily */
/* loaded from: classes.dex */
public final class yum extends nrd {
    public static final /* synthetic */ int c = 0;
    private static final aafx d = aafx.l("GH.HardwareKeyRcvr");
    public boolean a;
    public tsf b;

    @Override // defpackage.nrd
    protected final xdp a() {
        return new xdp("HardwareKeyReceiver");
    }

    @Override // defpackage.nrd
    public final void b(Context context, Intent intent) {
        KeyEvent keyEvent;
        Intent intent2;
        if (this.a && (keyEvent = (KeyEvent) intent.getParcelableExtra("android.intent.extra.KEY_EVENT")) != null && keyEvent.getAction() == 1) {
            int keyCode = keyEvent.getKeyCode();
            if (keyCode == 3) {
                ((aafu) d.j().aj((char) 10232)).w("Received KEYCODE_HOME");
                oeh.a().j(new ofe(nzy.t));
                this.b.j();
                return;
            }
            if (keyCode == 187) {
                ((aafu) d.j().aj((char) 10231)).w("Received KEYCODE_APP_SWITCH");
                oeh.a().j(new ofe(nzy.t));
                this.b.j();
                return;
            }
            if (keyCode != 209) {
                switch (keyCode) {
                    case 65537:
                        break;
                    case Action.TYPE_APP_ICON /* 65538 */:
                        byte[] byteArrayExtra = intent.getByteArrayExtra("car_display_id");
                        if (CarDisplayId.b((byteArrayExtra == null || byteArrayExtra.length == 0) ? CarDisplayId.a : (CarDisplayId) uic.i(byteArrayExtra, CarDisplayId.CREATOR))) {
                            ComponentName a = nou.a(lvf.b().c());
                            if (a == null) {
                                intent2 = null;
                            } else {
                                intent2 = new Intent("android.intent.action.MAIN");
                                intent2.setComponent(a);
                            }
                            if (intent2 != null) {
                                obd.e().b(intent2);
                                this.b.j();
                                break;
                            }
                        }
                        break;
                    case Action.TYPE_BACK /* 65539 */:
                        Intent c2 = nbf.c(nzy.H);
                        c2.putExtra("com.google.android.gms.car.EXTRA_CAR_ACTIVITY_FLAGS", 32);
                        oeh.a().i(c2);
                        this.b.j();
                        break;
                    case Action.TYPE_PAN /* 65540 */:
                        aafx aafxVar = d;
                        ((aafu) aafxVar.j().aj((char) 10235)).w("Received KEYCODE_TEL");
                        mmg mmgVar = new mmg(9);
                        aaqo aaqoVar = aaqo.HARDWARE_KEY_RECEIVER;
                        CarInfo carInfo = (CarInfo) lth.c(mmgVar, "GH.HardwareKeyRcvr", aaqoVar, aaqn.py, true, "Couldn't get CarInfo", new Object[0]);
                        if (!new klq(carInfo.e, carInfo.f).u(4, 5)) {
                            for (CarCall carCall : qcw.v().k()) {
                                qaf.a();
                                long epochMilli = Instant.now().minusMillis(carCall.f.d).toEpochMilli();
                                int i = carCall.e;
                                if (i == 2 || i == 9 || i == 1 || epochMilli < 3000) {
                                    ((aafu) aafxVar.j().aj(10230)).E("At the start of a call. Call State: %d, Call duration: %d", i, epochMilli);
                                    ((aafu) ((aafu) aafxVar.d()).aj((char) 10236)).w("Not launching dialer in response to KEYCODE_TEL");
                                    qcw.t().f(tjg.h(aaoo.GEARHEAD, aaqoVar, aaqn.px));
                                    this.b.j();
                                    break;
                                }
                            }
                        }
                        oeh.a().j(new ofe(nzy.b));
                        this.b.j();
                        break;
                    default:
                        ((aafu) ((aafu) d.d()).aj((char) 10229)).y("No processor for keycode: %d", keyEvent.getKeyCode());
                        break;
                }
                return;
            }
            ((aafu) d.j().aj((char) 10233)).w("Received KEYCODE_MEDIA, KEYCODE_MUSIC");
            ComponentName a2 = mpe.d().a(ofc.e);
            if (a2 == null) {
                a2 = nzy.f;
            }
            Intent c3 = nbf.c(a2);
            c3.putExtra("com.google.android.gms.car.EXTRA_CAR_ACTIVITY_FLAGS", 32);
            oeh.a().i(c3);
            this.b.j();
        }
    }
}
