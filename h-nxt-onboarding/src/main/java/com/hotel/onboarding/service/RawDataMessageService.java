package com.hotel.onboarding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.RawDataMessage;

public interface RawDataMessageService extends IService<RawDataMessage> {

    void dealRawDataMessage();

}
