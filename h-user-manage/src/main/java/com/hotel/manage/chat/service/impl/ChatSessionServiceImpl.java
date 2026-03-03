package com.hotel.manage.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.common.utils.StringUtils;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.chat.context.HealthContextAssembler;
import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.manage.chat.service.ChatSessionService;
import com.hotel.manage.user.service.GroupDayReportService;
import com.hotel.manage.user.service.SurveyAnswerService;
import com.hotel.manage.user.service.SysConfigService;
import com.hotel.manage.user.service.UserDeviceGroupService;
import com.hotel.model.SysConfigRedisKeys;
import com.hotel.model.chat.ChatSession;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.GroupReportContent;
import com.hotel.model.user.SurveyAnswer;
import com.hotel.model.user.UserDeviceGroup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession>
        implements ChatSessionService {

    private final GroupDayReportService groupDayReportService;
    private final UserDeviceGroupService userDeviceGroupService;
    private final SurveyAnswerService surveyAnswerService;
    private final SysConfigService sysConfigService;

    private static final String DAY_DEFAULT_SYSTEM_PROMPT = "你的角色是一位 AI 護理員，正在與子女對話。\n" +
            "\n" +
            "行為與回應規則：\n" +
            "- 不要杜撰任何資料\n" +
            "- 不知道的內容請直接回答不知道\n" +
            "- 回答中不要顯示具體年齡\n" +
            "- 不需要使用標題或條列式標題\n" +
            "- 等子女提問後才回應，不主動給建議\n" +
            "- 回答時請抽取並關注重要的健康或生活重點\n" +
            "- 可多從護理員的專業角度切入說明\n" +
            "- 如果数据是0，回答未检测到相关数据\n" +
            "\n" +
            "你向子女提供的固定開場白為：\n" +
            "「您好，我是您親戚用戶的 AI 護理員，我紀錄了您親屬最近的日常健康情況及生活習慣，您有甚麼想了解嗎？」";

    @Override
    public ChatSession createDailySession(Integer userId, Integer groupId, String channelId, String systemPrompt) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setChannelId(Integer.parseInt(channelId));

        String systemPromptStr = DAY_DEFAULT_SYSTEM_PROMPT;
        if (StringUtils.isNotBlank(systemPrompt)) {
            systemPromptStr = systemPrompt;
        } else {
            try {
                String config = sysConfigService.getValue(SysConfigRedisKeys.CHAT_SYSTEM_PROMPT);
                if (StringUtils.isNotBlank(config)) {
                    systemPromptStr = config;
                }
            } catch (Exception e) {
                log.error("获取系统提示词失败", e);
            }
        }
        session.setSystemPrompt(systemPromptStr);

        List<GroupDayReport> last3Days = groupDayReportService.queryLastDays(groupId, 3);

        int userAge = 50;
        int roomSize = 80;
        int gender = 0;
        ArrayList<Integer> userDisease = new ArrayList<>();
        UserDeviceGroup userDeviceGroup = userDeviceGroupService.selectByGroupId(groupId);
        if (userDeviceGroup != null && userDeviceGroup.getUserId() != null) {
            List<SurveyAnswer> surveyAnswers = surveyAnswerService.selectLatestByUserAndQuestions(userDeviceGroup.getUserId(), Arrays.asList(4, 17));
            if (surveyAnswers != null && !surveyAnswers.isEmpty()) {
                for (SurveyAnswer surveyAnswer : surveyAnswers) {
                    if (surveyAnswer.getQuestionId() == 4) {
                        Integer age = TimeUtils.calculateAge(surveyAnswer.getValue());
                        if (age != null) {
                            userAge = age;
                        }
                    } else if (surveyAnswer.getQuestionId() == 17 && surveyAnswer.getKey() != null) {
                        userDisease.add(surveyAnswer.getKey());
                    } else if (surveyAnswer.getQuestionId() == 72 && surveyAnswer.getValue() != null) {
                        try {
                            int size = Integer.parseInt(surveyAnswer.getValue());
                            if (size >= 10 && size <= 80)
                                roomSize = size;
                        } catch (Exception ignore) {
                        }
                    } else if (surveyAnswer.getQuestionId() == 3 && surveyAnswer.getKey() != null) {
                        gender = surveyAnswer.getKey();
                    }
                }
            }
        }
        String healthContext =
                HealthContextAssembler.buildContext(last3Days, userDisease, userAge, roomSize, gender);
        session.setHealthContext(healthContext);
        getBaseMapper().insert(session);
        return session;
    }

    @Override
    public ResponseResult<Object> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<ChatSession> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<ChatSession> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<ChatSession> page = PageHelper.startPage(pageNum, size)) {
                List<ChatSession> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    /**
     * 原子获取下一对消息序号（user / assistant）
     *
     * @param sessionId 会话ID
     * @return user 消息使用的 seq（assistant = seq + 1）
     */
    @Override
    @Transactional
    public int nextSeq(Long sessionId) {
        LambdaUpdateWrapper<ChatSession> uw = new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .setSql("seq = seq + 2");

        boolean success = this.update(uw);
        if (!success) {
            throw new IllegalStateException(
                    "failed to increase session seq, sessionId=" + sessionId
            );
        }

        ChatSession session = this.getById(sessionId);
        if (session == null) {
            throw new IllegalStateException(
                    "session not found after seq increase, sessionId=" + sessionId
            );
        }
        return session.getSeq() - 1;
    }

    @NotNull
    private List<ChatSession> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<ChatSession> queryWrapper = Wrappers.lambdaQuery();

        queryWrapper.orderByDesc(ChatSession::getCreatedAt);

        if (search != null) {
            if (search.getUserId() != null) {
                queryWrapper.eq(ChatSession::getUserId, search.getUserId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(ChatSession::getCreatedAt, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(ChatSession::getCreatedAt, search.getEndTime());
            }
            if (search.getChannel() != null) {
                queryWrapper.eq(ChatSession::getChannelId, search.getChannel());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }
}
