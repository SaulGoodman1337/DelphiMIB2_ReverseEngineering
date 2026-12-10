    /* JADX WARN: Type inference failed for: r0v27, types: [java.lang.Object, spe] */
    public final synchronized void E(CarDisplayId carDisplayId, zah zahVar, int i, int i2, Duration duration) {
        aafx aafxVar = b;
        ((aafu) ((aafu) aafxVar.d()).aj(795)).U("Received keycode %s on display %s, flags %s, repeatCount %s", zahVar == null ? null : String.format(Locale.US, "{keycode:%d, down:%b, metastate:%d, longpress:%b}", Integer.valueOf(zahVar.c), Boolean.valueOf(zahVar.d), Integer.valueOf(zahVar.e), Boolean.valueOf(zahVar.f)), carDisplayId, Integer.valueOf(i), Integer.valueOf(i2));
        jua.d();
        if (this.o) {
            int i3 = zahVar.c;
            if (i3 == 92 || i3 == 93 || i3 == 122 || i3 == 123) {
                ((aafu) aafxVar.j().aj(803)).y("Dropping unexpected keycode: %d", zahVar.c);
                return;
            }
            jwl f = f(carDisplayId);
            kwr j = j(carDisplayId);
            int i4 = zahVar.c;
            if (i4 == 84) {
                if (!f.j || !f.c) {
                    tic.a(this.d).c(tjg.h(aaoo.CAR_SERVICE, aaqo.ACTIVITY_MANAGER, aaqn.CG).l());
                    ((aafu) ((aafu) aafxVar.d()).aj((char) 802)).w("No activity shown on primary region, queuing search request");
                    f.h.add(new jwv(SystemClock.elapsedRealtime(), zahVar, i, i2));
                    j.V();
                    return;
                }
                i4 = 84;
            }
            if (i4 != 65537 && i4 != 209 && i4 != 84 && i4 != 65538 && i4 != 65540 && i4 != 3 && i4 != 187 && i4 != 65539) {
                if (i4 >= 65535) {
                    ((aafu) aafxVar.j().aj(798)).y("Dropping untranslated key: %d", zahVar.c);
                    return;
                }
                KeyEvent i5 = jtc.i(zahVar, i, i2, duration);
                ((aafu) aafxVar.j().aj(796)).y("Got android key event %d", i5.getKeyCode());
                int keyCode = i5.getKeyCode();
                if (keyCode != 222) {
                    switch (keyCode) {
                        default:
                            switch (keyCode) {
                                case 126:
                                case 127:
                                case 128:
                                case 129:
                                case 130:
                                    break;
                                default:
                                    int keyCode2 = i5.getKeyCode();
                                    if (keyCode2 != 5 && keyCode2 != 6 && keyCode2 != 91) {
                                        int i6 = carDisplayId.b;
                                        j.aq(i5);
                                        return;
                                    }
                                    ((aafu) aafxVar.j().aj(797)).y("Got phone key event %d", i5.getKeyCode());
                                    jth jthVar = ((juy) this.H).t.B;
                                    if (jthVar != null) {
                                        afk afkVar = jthVar.b;
                                        synchronized (afkVar) {
                                            for (int i7 = 0; i7 < afkVar.d; i7++) {
                                                try {
                                                    try {
                                                        rys rysVar = (rys) afkVar.g(i7);
                                                        if (rysVar.a > 0) {
                                                            rysVar.b.e(i5);
                                                        }
                                                    } catch (RemoteException e) {
                                                        ((aafu) ((aafu) ((aafu) jth.a.f()).r(e)).aj(206)).w("Error calling onInput()");
                                                    }
                                                } finally {
                                                }
                                            }
                                        }
                                        return;
                                    }
                                    break;
                            }
                        case 85:
                        case 86:
                        case 87:
                        case 88:
                        case 89:
                        case 90:
                            U(i5);
                            return;
                    }
                }
                U(i5);
                return;
            }
            if (!this.h.bl()) {
                ((aafu) ((aafu) aafxVar.d()).aj((char) 801)).w("Ignoring app-keys until car connected");
                return;
            }
            if (zahVar.c == 3 && this.B && CarDisplayId.b(carDisplayId) && ((juy) this.G).L == null) {
                aH(carDisplayId, zahVar, i, i2, duration);
                return;
            }
            Boolean bool = Boolean.TRUE;
            zxb o = zxb.o(84, bool, Integer.valueOf(Action.TYPE_APP_ICON), bool, Integer.valueOf(Action.TYPE_PAN), bool, Integer.valueOf(Action.TYPE_BACK), bool, 65537, bool, 209, bool, 187, bool);
            if (o.containsKey(Integer.valueOf(zahVar.c)) && ((Boolean) o.get(Integer.valueOf(zahVar.c))).booleanValue()) {
                aH(carDisplayId, zahVar, i, i2, duration);
                return;
            }
            if (!zahVar.d) {
                if (!((jvy) j).E) {
                    ((aafu) aafxVar.j().aj(800)).y("Window manager not compositing, queuing keycode:%d", zahVar.c);
                    f.g.add(Pair.create(Long.valueOf(SystemClock.elapsedRealtime()), zahVar));
                    j.V();
                } else {
                    if (f.b) {
                        aI(zahVar, carDisplayId);
                        return;
                    }
                    ((aafu) aafxVar.j().aj(799)).y("onKeyEvent called while not started. queuing keycode:%d", zahVar.c);
                    f.g.add(Pair.create(Long.valueOf(SystemClock.elapsedRealtime()), zahVar));
                    j.V();
                }
            }
        }
    }

