package com.hotel.common.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.model.response.result.ResponseResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class ResponseUtil {
    public static void  out(HttpServletResponse response, ResponseResult responseResult){
        ObjectMapper objectMapper = new ObjectMapper();
        response.setStatus(HttpStatus.OK.value());
        response.setContentType(MediaType.APPLICATION_JSON_UTF8_VALUE);
        try {
            PrintWriter writer = response.getWriter();
            objectMapper.writeValue(writer,responseResult);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
