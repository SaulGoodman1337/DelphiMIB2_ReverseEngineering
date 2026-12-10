    private final void aH(CarDisplayId carDisplayId, zah zahVar, int i, int i2, Duration duration) {
        KeyEvent i3 = jtc.i(zahVar, i, i2, duration);
        ((aafu) ((aafu) b.d()).aj((char) 723)).A("Forwarding %s", i3);
        Intent intent = new Intent("android.intent.action.projected.KEY_EVENT");
        intent.setPackage(this.C);
        intent.putExtra("android.intent.extra.KEY_EVENT", i3);
        intent.putExtra("car_display_id", uic.l(carDisplayId));
        intent.addFlags(268435456);
        this.d.sendBroadcast(intent);
    }

    private final void aI(zah zahVar, CarDisplayId carDisplayId) {
        CarRegionId carRegionId = new CarRegionId(0, carDisplayId);
        ComponentName componentName = ((juy) this.G).L;
        if (componentName != null) {
            ((aafu) ((aafu) b.d()).aj((char) 730)).A("Using app key override %s", componentName);
        } else {
            int i = zahVar.c;
            aafx aafxVar = b;
            if (i != 3) {
                ((aafu) aafxVar.j().aj((char) 728)).w("Not an app key.");
                componentName = null;
            } else {
                ((aafu) aafxVar.j().aj((char) 729)).w("Got keycode for home.");
                componentName = (ComponentName) ay(carRegionId).first;
            }
        }
        Intent component = new Intent().setComponent(componentName);
        if (componentName != null) {
            au(component, carRegionId);
        }
    }
