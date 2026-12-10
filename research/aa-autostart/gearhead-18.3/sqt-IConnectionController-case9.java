                parcel2.writeNoException();
                break;
            case 9:
                ComponentName componentName4 = (ComponentName) jsq.a(parcel, ComponentName.CREATOR);
                jsq.d(parcel);
                this.a.L = componentName4;
                ((aafu) juy.b.j().aj(415)).A("Setting appkey override for component %s", componentName4);
                parcel2.writeNoException();
                break;
            case 10:
                long readLong = parcel.readLong();
