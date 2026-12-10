        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void handlerInvoke(int n, int n2, int n3, Method method, int n4, Object[] objectArray) {
        try {
            StringBuffer stringBuffer;
            if (null == method) {
                throw new NullPointerException("method");
            }
            if (null == this.aslThread && this.getEventDispatcher().getTask("hsmtask").isInCurrentMIBThread()) {
                this.aslThread = Thread.currentThread();
            }
            if (null != this.aslThread && this.aslThread != Thread.currentThread()) {
                stringBuffer = new StringBuffer();
                stringBuffer.append("Invocation of DSIProxy in wrong thread! ");
                Utils.appendInstanceMethod(stringBuffer, RuntimeGeneratedConstants.SERVICE_TS_NS[n], n2, method.getName());
                stringBuffer.append(". Execution will continue ...");
                this.error(new DSIProxyException(stringBuffer.toString()));
            } else if (this.handleInvokeInvokedFlag) {
                stringBuffer = new StringBuffer();
                stringBuffer.append("Multiple invocation of 'handlerInvoke' method. This call: ");
                Utils.appendInstanceMethod(stringBuffer, RuntimeGeneratedConstants.SERVICE_TS_NS[n], n2, method.getName());
                stringBuffer.append(". Running call: ");
                Utils.appendInstanceMethod(stringBuffer, RuntimeGeneratedConstants.SERVICE_TS_NS[this.handleInvokeServiceTypeIdx], this.handleInvokeInstanceId, this.handleInvokeMethod.getName());
                stringBuffer.append(". Execution will continue ...");
                this.error(new DSIProxyException(stringBuffer.toString()));
            } else {
                this.handleInvokeServiceTypeIdx = n;
                this.handleInvokeInstanceId = n2;
                this.handleInvokeMethod = method;
                this.handleInvokeInvokedFlag = true;
            }
            int n5 = Utils.getInstDepObjIdx(n, n2);
            String string = RuntimeGeneratedConstants.SERVICE_TS_NS[n];
            if (!this.registeredDSIServices.get(n5)) {
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append("The DSI service instance is not available: ");
                Utils.appendInstanceMethod(stringBuffer2, string, n2, method.getName());
                this.error(new DSIProxyException(stringBuffer2.toString()));
            } else {
                String string2 = method.getName().intern();
                if (n4 == -1) {
                    n4 = ServiceManager.reflectionFactory.getServicesMmao(n).getIndex(string, string2, (Class[])method.getParameterTypes());
                }
                Utils.putRuntimeServiceMethodName(n, n4, string2);
                int n6 = Cfg.PT.getSyncRequestIndex(n, n4);
                if (string2 == SET_NOTIFICATION_NAME || string2 == CLEAR_NOTIFICATION_NAME) {
                    this.handleChangeNotification(n, n2, n3, string2, n4, objectArray);
                } else if (n6 < 0) {
                    this.handleNonSyncInvoke(n, n2, n3, string2, n4, objectArray);
                } else {
                    this.handleSyncInvoke(n, n2, n3, n4, n6, objectArray);
                }
            }
        }
        finally {
            this.handleInvokeInvokedFlag = false;
            DSIProxyTarget.release(objectArray);
