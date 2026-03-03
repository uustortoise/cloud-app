package com.hotel.common.utils;

import com.hotel.common.utils.push.AndroidNotification;
import com.hotel.common.utils.push.PushClient;
import com.hotel.common.utils.push.android.AndroidListcast;
import com.hotel.common.utils.push.android.AndroidUnicast;
import com.hotel.common.utils.push.ios.IOSListcast;
import com.hotel.common.utils.push.ios.IOSUnicast;
import com.hotel.common.constants.SecurityConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


/**
 * 友盟 app消息推送
 * 如需其他推送方式,请参考友盟sdk
 * <p>
 * 微信模板信息推送
 * access_token必须查找数据库再传参数,因为会半小时定时恒信access_token
 */
public class PushUtil {
    private static PushClient client = new PushClient();
    private static final Logger LOGGER = LoggerFactory.getLogger(PushUtil.class);

    /**
     * 安卓推送消息 单个
     *
     * @param appKey
     * @param appMasterSecret
     * @param deviceToken
     * @param title
     * @param ticker
     * @param content
     * @param fields
     * @return
     * @throws Exception
     */
    public static boolean sendAndroidUnicast(String appKey, String appMasterSecret, String deviceToken, String title, String ticker, String content, Map<String, String> fields) throws Exception {
        AndroidUnicast unicast = new AndroidUnicast(appKey, appMasterSecret);
        // TODO Set your device token
        if (StringUtils.isBlank(deviceToken)) {
            return false;
        }
        unicast.setDeviceToken(deviceToken);
        unicast.setTicker(ticker);
        unicast.setTitle(title);
        unicast.setText(content);
        unicast.goCustomAfterOpen("");   // 点击推送消息到app特定页面
        unicast.setDisplayType(AndroidNotification.DisplayType.NOTIFICATION);
        // TODO Set 'production_mode' to 'false' if it's a test device.
        // For how to register a test device, please see the developer doc.
        unicast.setProductionMode();
        // Set customized fields
        // 自定义字段
        Set<String> keys = fields.keySet();
        for (String key : keys) {
            String value = fields.get(key);
            if (StringUtils.isNotBlank(value)) {
                unicast.setExtraField(key, value);
            }
        }
        return client.send(unicast);
    }

    /**
     * 安卓推送消息 单个
     *
     * @param fields
     * @param deviceToken
     * @param content
     * @param fields
     * @return
     * @throws Exception
     */
    public static boolean sendAndroidUnicast(String deviceToken, String title, String ticker, String content, Map<String, String> fields) throws Exception {
        return sendAndroidUnicast(SecurityConstants.APPKEY_ANDROID, SecurityConstants.APPSECRET_ANDROID, deviceToken, title, ticker, content, fields);
    }

    /**
     * ios推送消息  单个
     *
     * @param deviceToken
     * @param content
     * @param fields
     * @return
     * @throws Exception
     */
    public static boolean sendIOSUnicast(String deviceToken, String content, Map<String, String> fields) throws Exception {
        IOSUnicast unicast = new IOSUnicast(SecurityConstants.APPKEY_IOS, SecurityConstants.APPSECRET_IOS);
        // TODO Set your device token
        if (StringUtils.isBlank(deviceToken)) {
            return false;
        }
        unicast.setDeviceToken(deviceToken);
        unicast.setAlert(content);
        unicast.setBadge(0);
        unicast.setSound("default");
        // TODO set 'production_mode' to 'true' if your app is under production mode
        /**                   注意
         *              ios测试用testMode
         *              ios正式用productionMode
         **/
        //      unicast.setTestMode();          // 测试
        unicast.setProductionMode();    // 正式
        // Set customized fields
        // 自定义字段
        Set<String> keys = fields.keySet();
        for (String key : keys) {
            String value = fields.get(key);
            if (StringUtils.isNotBlank(value)) {
                unicast.setCustomizedField(key, value);
            }
        }
        return client.send(unicast);
    }

    public static boolean sendAndroidListCast(String deviceTokens, String title, String ticker, String content, Map<String, String> fields) throws Exception {
        return sendAndroidListCast(SecurityConstants.APPKEY_ANDROID, SecurityConstants.APPSECRET_ANDROID, deviceTokens, title, ticker, content, fields);
    }

    /**
     * 安卓列推消息 多个
     *
     * @param appKey
     * @param appMasterSecret
     * @param deviceTokens
     * @param title
     * @param ticker
     * @param content
     * @param fields
     * @return
     * @throws Exception
     */
    public static boolean sendAndroidListCast(String appKey, String appMasterSecret, String deviceTokens, String title, String ticker, String content, Map<String, String> fields) throws Exception {
        AndroidListcast listcast = new AndroidListcast(appKey, appMasterSecret);
        // TODO Set your device token
        if (StringUtils.isBlank(deviceTokens)) {
            return false;
        }
        listcast.setDeviceTokens(deviceTokens);
        listcast.setTicker(ticker);
        listcast.setTitle(title);
        listcast.setText(content);
        listcast.goCustomAfterOpen("");   // 点击推送消息到app特定页面
        listcast.setDisplayType(AndroidNotification.DisplayType.NOTIFICATION);
        // TODO Set 'production_mode' to 'false' if it's a test device.
        // For how to register a test device, please see the developer doc.
        listcast.setProductionMode();
        // Set customized fields
        // 自定义字段
        Set<String> keys = fields.keySet();
        for (String key : keys) {
            String value = fields.get(key);
            if (StringUtils.isNotBlank(value)) {
                listcast.setExtraField(key, value);
            }
        }
        return client.send(listcast);
    }

    /**
     * ios列推消息  多个
     *
     * @param deviceTokens
     * @param content
     * @param fields
     * @return
     * @throws Exception
     */
    public static boolean sendIOSListcast(String deviceTokens, String content, Map<String, String> fields) throws Exception {
        IOSListcast listcast = new IOSListcast(SecurityConstants.APPKEY_IOS, SecurityConstants.APPSECRET_IOS);
        // TODO Set your device token
        if (StringUtils.isBlank(deviceTokens)) {
            return false;
        }
        listcast.setDeviceTokens(deviceTokens);
        listcast.setAlert(content);
        listcast.setBadge(0);
        listcast.setSound("default");
        // TODO set 'production_mode' to 'true' if your app is under production mode
        /**                   注意
         *              ios测试用testMode
         *              ios正式用productionMode
         **/
//        listcast.setTestMode();          // 测试
        listcast.setProductionMode();    // 正式
        // Set customized fields
        // 自定义字段
        Set<String> keys = fields.keySet();
        for (String key : keys) {
            String value = fields.get(key);
            if (StringUtils.isNotBlank(value)) {
                listcast.setCustomizedField(key, value);
            }
        }
        return client.send(listcast);
    }

    public static void main(String[] args) {
        long start = new Date().getTime();
        for (int i = 0; i < 1; i++) {
            // 微信
            /*String s = PushUtil.sendWxMomentMsg("hello",
                    CodeTypeConstant.WX_TEMPLATE_THEME_501,
                    "2020-2-1",
                    "点击查看动态信息",
                    "oI4yO1pSRrmZRGSulYTzc5Aezr34",
                    "https://www.baidu.com",
                    "14_Nx_URMGIqCaeaiCGmEmc6vw62ps6rfcfO_Xi94evwq02ivvDeL8oJtPLiN71NXI50NoWHeN-Spnc4jj38mQZMc8LL5p3ZlAksz2FngucjaG05ggnbU0lfOzkb7_LJJ3X5HLuOo08_KuvpTboVLLcAJANDD");
            System.out.println(s);*/
            // app
            try {
                Map<String, String> fields = new HashMap<>();
                fields.put("afterOpenType", String.valueOf(400));
                fields.put("momentId", String.valueOf(233));
                fields.put("mediaType", String.valueOf(101));
//                PushUtil.sendAndroidListCast(
//                        "Ap5yVYZ6Vv1l-saOPK67in4KzD39kYyZ9ccCamv-RIxQ",
//                        "hotel",
//                        "hotel",
//                        "hello test!",
//                        fields
//                );
                PushUtil.sendAndroidListCast(SecurityConstants.APPKEY_ANDROID_ALIONZ
                        , SecurityConstants.APPSECRET_ANDROID_ALIONZ, "AjVEPfC1B_ERtRDuSC-O7bO0otXE5JJ0hzwm9tD4hpd7"
                        , "hotel", "hotel", "hello test!"
                        , fields);
                // 推送ios
                /*PushUtil.sendIOSListcast(
                        "f7ab30cd6c1e576470bb4275a376bbc2ad1004af59cd055aab50ed7e56ea4f16," +
                                "b81fe7679a9bedd26af4e4290ff810c35b6657a143b3736280b25512eef96d85",
                        "hello test!",
                        fields
                );*/
            } catch (Exception e) {
                LOGGER.info(">>>>>>>>>>>>>>>>app推送消息失败!");
                e.printStackTrace();
            }
            System.out.println(i);
        }
        long end = new Date().getTime();
        System.out.println(">>>>>>>>>>>>>>>>>>>用时 " + (end - start) + " 毫秒");
    }
}
