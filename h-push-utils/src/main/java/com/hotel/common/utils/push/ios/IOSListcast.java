package com.hotel.common.utils.push.ios;

import com.hotel.common.utils.push.IOSNotification;

public class IOSListcast extends IOSNotification {
    public IOSListcast(String appkey, String appMasterSecret) throws Exception {
        setAppMasterSecret(appMasterSecret);
        setPredefinedKeyValue("appkey", appkey);
        this.setPredefinedKeyValue("type", "listcast");
    }

    public void setDeviceTokens(String tokens) throws Exception {
        setPredefinedKeyValue("device_tokens", tokens);
    }
}
