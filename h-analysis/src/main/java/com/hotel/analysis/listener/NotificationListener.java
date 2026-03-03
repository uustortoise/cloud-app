package com.hotel.analysis.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.analysis.service.NotificationLogService;
import com.hotel.analysis.service.UserDeviceGroupService;
import com.hotel.analysis.service.UserInfoService;
import com.hotel.common.constants.CommonConstants;
import com.hotel.common.constants.MQConstants;
import com.hotel.common.constants.SecurityConstants;
import com.hotel.common.utils.PushUtil;
import com.hotel.common.utils.StringUtils;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Slf4j
public class NotificationListener {

    @Autowired
    private NotificationLogService notificationLogService;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserDeviceGroupService userDeviceGroupService;

    @RabbitListener(
            queues = MQConstants.Queue.Q_NOTIFICATION_MESSAGE_DEAD,
            ackMode = "MANUAL"
    )
    public void handleDeadMessage(Channel channel, Message message) throws Exception {
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }

    @RabbitListener(
            queues = MQConstants.Queue.Q_NOTIFICATION_MESSAGE,
            ackMode = "AUTO",
            containerFactory = "notificationRabbitListenerContainerFactory"
    )
    public void handleMessage(Message messages, Channel channel) throws IOException {

        log.info("NotificationListener trigger: {}", new String(messages.getBody()));

        Map<String, Object> headers = messages.getMessageProperties().getHeaders();

        int messageType = (int) headers.getOrDefault("type", 0);

        if (messageType == 0) {
            List<NotificationLog> pendingList = notificationLogService.lambdaQuery()
                    .eq(NotificationLog::getStatus, 0)
                    .list();

            if (pendingList.isEmpty()) {
                log.info("no pending notifications.");
                return;
            }
            /* 查询用户设备（一个 userId 允许多个设备） */
            Set<Integer> userIds = pendingList.stream()
                    .map(NotificationLog::getUserId)
                    .collect(Collectors.toSet());

            Map<Integer, Map<Integer, UserInfo>> userDeviceMap =
                    userInfoService.listByUserIds(userIds).stream()
                            .collect(Collectors.groupingBy(
                                    UserInfo::getUserId,
                                    Collectors.toMap(
                                            UserInfo::getDeviceType,
                                            u -> u,
                                            (a, b) -> a //同 userId + deviceType 冲突时取第一个
                                    )
                            ));

            Map<Integer, Map<Integer, List<NotificationLog>>> typeGroup =
                    pendingList.stream()
                            .collect(Collectors.groupingBy(
                                    NotificationLog::getType,
                                    Collectors.groupingBy(log -> {
                                        Integer deviceType = log.getChannel();
                                        return deviceType != null ? deviceType : -1;
                                    })
                            ));

            List<Integer> successIds = new ArrayList<>();

            typeGroup.forEach((type, deviceTypeGroup) -> {

                deviceTypeGroup.forEach((deviceType, logs) -> {

                    if (logs.isEmpty()) return;

                    NotificationLog first = logs.get(0);
                    String title = first.getTitle();
                    String content = first.getContent();

                    Map<Integer, Map<String, List<NotificationLog>>> deviceTypeTokenLogMap =
                            logs.stream()
                                    .flatMap(log -> {
                                        Map<Integer, UserInfo> deviceMap = userDeviceMap.get(log.getUserId());
                                        if (deviceMap == null) return Stream.empty();

                                        Stream<Map.Entry<Integer, UserInfo>> primary =
                                                Optional.ofNullable(deviceMap.get(deviceType))
                                                        .map(u -> Stream.<Map.Entry<Integer, UserInfo>>of(
                                                                new AbstractMap.SimpleEntry<>(deviceType, u)
                                                        ))
                                                        .orElseGet(Stream::empty);

                                        Stream<Map.Entry<Integer, UserInfo>> extra =
                                                (deviceType == 3)
                                                        ? Optional.ofNullable(deviceMap.get(4))
                                                        .map(u -> Stream.<Map.Entry<Integer, UserInfo>>of(
                                                                new AbstractMap.SimpleEntry<>(4, u)
                                                        ))
                                                        .orElseGet(Stream::empty)
                                                        : Stream.empty();

                                        return Stream.concat(primary, extra)
                                                .map(e -> new AbstractMap.SimpleEntry<>(
                                                        e.getKey(),
                                                        new AbstractMap.SimpleEntry<>(
                                                                e.getValue().getDeviceToken(), log
                                                        )
                                                ));
                                    })
                                    .filter(e -> StringUtils.isNotBlank(e.getValue().getKey()))
                                    .collect(Collectors.groupingBy(
                                            Map.Entry::getKey,   // actual deviceType（3 或 4）
                                            Collectors.groupingBy(
                                                    e -> e.getValue().getKey(), // token
                                                    Collectors.mapping(
                                                            e -> e.getValue().getValue(),
                                                            Collectors.toList()
                                                    )
                                            )
                                    ));

                    deviceTypeTokenLogMap.forEach((actualDeviceType, tokenLogMap) -> {
                        if (tokenLogMap.isEmpty()) return;

                        List<String> tokens = new ArrayList<>(tokenLogMap.keySet());
                        batchesSend(type, actualDeviceType, tokens, title, content, tokenLogMap, successIds);
                    });
                });
            });

            if (!successIds.isEmpty()) {
                notificationLogService.lambdaUpdate()
                        .in(NotificationLog::getId, successIds)
                        .set(NotificationLog::getStatus, 1)
                        .update();
            }
        }
    }

    private void batchesSend(Integer type, Integer deviceType, List<String> tokens, String title, String content, Map<String, List<NotificationLog>> tokenLogMap, List<Integer> successIds) {
        List<List<String>> batches = splitList(tokens, 500);

        for (List<String> batch : batches) {
            String tokenStr = String.join(",", batch);
            try {
                boolean success = pushMessage(deviceType, tokenStr, title, content);
                if (success) {
                    for (String token : batch) {
                        List<NotificationLog> related = tokenLogMap.get(token);
                        if (related != null) {
                            related.forEach(l -> successIds.add(l.getId()));
                        }
                    }
                    log.info("Batch push OK: type={}, deviceType={}, batchSize={}",
                            type, deviceType, batch.size());
                } else {
                    log.warn("Batch push FAILED: type={}, deviceType={}, batchSize={}",
                            type, deviceType, batch.size());
                }
            } catch (Exception e) {
                log.error("Push exception: type={}, deviceType={}, batchSize={}",
                        type, deviceType, batch.size(), e);
            }
        }
    }

    private <T> List<List<T>> splitList(List<T> list, int batchSize) {
        List<List<T>> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            result.add(list.subList(i, Math.min(i + batchSize, list.size())));
        }
        return result;
    }

    private boolean pushMessage(int deviceType, String tokens, String title, String content) throws Exception {

        if (StringUtils.isBlank(tokens)) {
            log.warn("pushMessage skipped: tokens empty");
            return false;
        }

        String[] arr = tokens.split(",");
        int count = arr.length;

        String appKey = "";
        String appSecret = "";
        if (CommonConstants.CHANNEL_ANDROID_ALIONZ.equals(deviceType + "")) { // Android
            appKey = SecurityConstants.APPKEY_ANDROID_ALIONZ;
            appSecret = SecurityConstants.APPSECRET_ANDROID_ALIONZ;
        } else if (CommonConstants.CHANNEL_ANDROID_ALIONZ_FAMILY.equals(deviceType + "")) {
            appKey = SecurityConstants.APPKEY_ANDROID_ALIONZ_FAMILY;
            appSecret = SecurityConstants.APPSECRET_ANDROID_ALIONZ_FAMILY;
        } else if (CommonConstants.CHANNEL_ANDROID_ALIONZ_SELF.equals(deviceType + "")) {
            appKey = SecurityConstants.APPKEY_ANDROID_ALIONZ_SELF;
            appSecret = SecurityConstants.APPSECRET_ANDROID_ALIONZ_SELF;
        }
        if (StringUtils.isNotBlank(appKey) && StringUtils.isNotBlank(appSecret)) {
            if (count == 1) {
                return PushUtil.sendAndroidUnicast(
                        appKey, appSecret,
                        arr[0].trim(),
                        title, title, content,
                        new HashMap<>()
                );
            } else {
                return PushUtil.sendAndroidListCast(
                        appKey, appSecret,
                        tokens,
                        title, title, content,
                        new HashMap<>()
                );
            }
        }
        return false;
    }
}