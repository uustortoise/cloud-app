package com.hotel.gateway.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.gateway.mapper.RawDataMessageMapper;
import com.hotel.gateway.service.RawDataMessageService;
import com.hotel.model.nxt.RawDataMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RawDataMessageServiceImpl extends ServiceImpl<RawDataMessageMapper, RawDataMessage> implements RawDataMessageService {

}
