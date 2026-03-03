package com.hotel.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ProxyHttpUtil {

    public static ResponseEntity<byte[]> handleRequest(String host, String path, MultiValueMap<String, String> header
            , RestTemplate restTemplate, HttpServletRequest request
            , byte[] body) throws URISyntaxException {

        String queryString = request.getQueryString();
        if (queryString != null && !queryString.isEmpty()) {
            path = path + "?" + queryString;
        }
        URI targetUri = new URI(host + path);

        HttpHeaders headers = ProxyHttpUtil.getRequestHeaders(request);
        headers.add("host", targetUri.getHost());
        log.info("接口转发method: {} url : {} header : {}\r\n", request.getMethod(), targetUri, headers);

        if (header != null && !header.isEmpty()) {
            headers.addAll(header);
        }
        ResponseEntity<byte[]> result;
        try {
            result = restTemplate.exchange(targetUri, HttpMethod.valueOf(request.getMethod()), new HttpEntity<>(body, headers), byte[].class);
        } catch (HttpClientErrorException | HttpServerErrorException exp) {
            log.error("接口转发exception : {}\r\n exception: ", exp.getMessage(), exp);
            return new ResponseEntity<>(exp.getResponseBodyAsByteArray(), ProxyHttpUtil.getResponseHeaders(exp.getResponseHeaders()), exp.getStatusCode());
        } catch (Exception exp) {
            log.error("接口转发exception : {}\r\n exception: ", exp.getMessage(), exp);
            return new ResponseEntity<>(exp.getMessage().getBytes(StandardCharsets.UTF_8), ProxyHttpUtil.getResponseHeaders(new HttpHeaders()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(result.getBody(), ProxyHttpUtil.getResponseHeaders(result.getHeaders()), result.getStatusCode());
    }

    public static HttpHeaders getRequestHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            if (headerName.equalsIgnoreCase("referer")
                    || headerName.equalsIgnoreCase("token")
                    || headerName.equalsIgnoreCase("channel")
                    || headerName.equalsIgnoreCase("origin")
                    || headerName.equalsIgnoreCase("host"))
                continue;
            List<String> headerValues = Collections.list(request.getHeaders(headerName));
            headers.put(headerName, headerValues);
        }
        return headers;
    }

    public static HttpHeaders getResponseHeaders(HttpHeaders originHeaders) {
        HttpHeaders header = new HttpHeaders();
        if (originHeaders == null)
            return header;
        for (Map.Entry<String, List<String>> item : originHeaders.entrySet()) {
            String key = item.getKey();
            if (key.equalsIgnoreCase("referer")
                    || key.equalsIgnoreCase("token")
                    || key.equalsIgnoreCase("channel")
                    || key.equalsIgnoreCase("origin")
                    || key.equalsIgnoreCase("access-control-allow-origin")) {
                continue;
            }
            header.put(key, item.getValue());
        }
        return header;
    }

}
