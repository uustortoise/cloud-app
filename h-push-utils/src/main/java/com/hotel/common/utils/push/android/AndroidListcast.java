package com.hotel.common.utils.push.android;


import com.hotel.common.utils.push.AndroidNotification;

public class AndroidListcast extends AndroidNotification {
    public AndroidListcast(String appkey, String appMasterSecret) throws Exception {
        setAppMasterSecret(appMasterSecret);
        setPredefinedKeyValue("appkey", appkey);
        this.setPredefinedKeyValue("type", "listcast");
    }

    public void setDeviceTokens(String tokens) throws Exception {
        setPredefinedKeyValue("device_tokens", tokens);
    }

}