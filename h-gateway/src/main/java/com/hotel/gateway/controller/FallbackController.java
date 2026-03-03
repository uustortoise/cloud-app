package com.hotel.gateway.controller;

import com.hotel.gateway.service.RawDataMessageService;
import com.hotel.model.nxt.RawDataMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebExchangeDecorator;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.*;

@RestController
@Slf4j
public class FallbackController {

    @Autowired
    private RawDataMessageService rawDataMessageService;

    @RequestMapping(value = "/fallback")
    @ResponseStatus
    public Mono<Map<String, Object>> fallback(ServerWebExchange exchange, Throwable throwable) {
        Map<String, Object> result = new HashMap<>(8);
        ServerWebExchange delegate = ((ServerWebExchangeDecorator) exchange).getDelegate();
        result.put("path", delegate.getRequest().getPath().pathWithinApplication().value());
        result.put("method", delegate.getRequest().getMethodValue());
        result.put("params", delegate.getRequest().getQueryParams());
        result.put("timestamp", System.currentTimeMillis());
        Exception exception = exchange.getAttribute(ServerWebExchangeUtils.CIRCUITBREAKER_EXECUTION_EXCEPTION_ATTR);
        HashSet<URI> uris = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ORIGINAL_REQUEST_URL_ATTR);
        if (uris != null && !uris.isEmpty()) {
            for (URI uri : uris) {
                if (uri.getScheme().contentEquals("http") || uri.getScheme().contentEquals("https")) {
                    result.put("path", uri.getPath());
                    break;
                }
            }
        }
        if (null != exception) {
            result.put("message", exception.getMessage());
        } else {
            result.put("message", throwable.getMessage());
        }
        return DataBufferUtils.join(delegate.getRequest().getBody())
                .map((DataBuffer dataBuffer) -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);
                    return bytes;
                })
                .defaultIfEmpty(new byte[0])
                .flatMap(bytes -> {
                    if (bytes.length > 0) {
                        Base64.Encoder base64Encoder = Base64.getEncoder();
                        log.error("fallbackStart\n{} time:{} body:{}\nfallbackEnd", result, result.get("timestamp"), new String(base64Encoder.encode(bytes)));
                    } else {
                        log.error("fallbackStart\n{} time:{}\nfallbackEnd", result, result.get("timestamp"));
                    }
                    handleException((String) result.get("method"), (String) result.get("path")
                            , (MultiValueMap<String, String>) result.get("params"), bytes, (Long) result.get("timestamp"));
                    return Mono.just(result);
                });
    }

    private void handleException(String method, String path, MultiValueMap<String, String> params, byte[] body, long timestamp) {
        if ("POST".equals(method) && path.startsWith("/nxt/write") && body != null && body.length > 0) {
            try {
                RawDataMessage rawDataMessage = new RawDataMessage();
                rawDataMessage.setTime(new Date(timestamp));
                rawDataMessage.setData(body);
                rawDataMessageService.save(rawDataMessage);
            } catch (Exception e) {
                log.error("RawDataMessage save error", e);
            }
        }
    }

}
