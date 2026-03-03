package com.hotel.onboarding.controller;

import com.hotel.api.nxt.NXTControllerApi;
import com.hotel.common.constants.MQConstants;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Date;

@RestController
@Slf4j
public class NXTController implements NXTControllerApi {

    @Autowired
    private AmqpTemplate amqpTemplate;


    @Override
    @PostMapping(value = "/write")
    public Mono<ResponseResult<Object>> write(ServerHttpRequest request) {
        Date date = new Date();
        return DataBufferUtils.join(request.getBody())
                .map((DataBuffer dataBuffer) -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);
                    return bytes;
                })
                .defaultIfEmpty(new byte[0])
                .flatMap(bytes -> {
                    if (bytes.length > 0) {
                        amqpTemplate.convertAndSend(MQConstants.Queue.Q_NXT_BOARDING_MESSAGE, bytes, message -> {
                            message.getMessageProperties()
                                    .setHeader("timestamp", date);
                            return message;
                        });
                    }
                    return Mono.just(new ResponseResult<>(CommonCode.SUCCESS));
                });
    }

    @Override
    @PostMapping(value = "/write2")
    public ResponseResult<Object> write2(ServerHttpRequest request, byte[] body) {
        Date date = new Date();
        amqpTemplate.convertAndSend(MQConstants.Queue.Q_NXT_BOARDING_MESSAGE, body, message -> {
            message.getMessageProperties()
                    .setHeader("timestamp", date);
            return message;
        });
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

}


