package com.hotel.common.exception;

import com.google.common.collect.ImmutableMap;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.code.ResultCode;
import com.hotel.model.response.result.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.engine.path.PathImpl;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * 统一异常捕获类
 */
@Slf4j
@RestControllerAdvice
public class ExceptionCatch {

    /**
     * 使用 ImmutableMap 存放异常类型 和 错误代码 的映射
     * ImmutableMap 特点是 : 一旦创建不可改变, 并且线程安全
     */
    private static ImmutableMap<Class<? extends Throwable>, ResultCode> exceptionsMap;

    // 使用builder来构建一个异常类型和错误代码的异常映射
    protected static ImmutableMap.Builder<Class<? extends Throwable>, ResultCode> builder = ImmutableMap.builder();

    static {
        // 在这里加入一些基础的异常类型判断
        builder.put(HttpMessageNotReadableException.class, CommonCode.INVALID_PARAM);
        builder.put(BindException.class, CommonCode.INVALID_PARAM);
        builder.put(MissingServletRequestParameterException.class, CommonCode.INVALID_PARAM);// spring web
        builder.put(ConstraintViolationException.class, CommonCode.INVALID_PARAM);// hibernate-validator 约束违例异常
        builder.put(MethodArgumentTypeMismatchException.class, CommonCode.INVALID_PARAM);// 参数类型不匹配
        builder.put(MethodArgumentNotValidException.class, CommonCode.INVALID_PARAM);// 参数验证不通过
        builder.put(HttpRequestMethodNotSupportedException.class, CommonCode.METHOD_NOT_SUPPORTED);// 请求方式不对 get post
        builder.put(HttpMediaTypeNotSupportedException.class, CommonCode.INVALID_PARAM);// Http媒体类型不支持的异常,比如非json
        //builder.put(AccessDeniedException.class, CommonCode.NO_ACCESS);// 没有访问权限
    }

    // json 参数校验不通过异常捕获
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseResult<Object> exception(MethodArgumentNotValidException e) {

        BindingResult bindingResult = e.getBindingResult();
        HashMap<String, String> errorMap = new HashMap<>();

        if (bindingResult != null && bindingResult.hasErrors()) {
            List<FieldError> fieldErrors = bindingResult.getFieldErrors();
            fieldErrors.forEach((fieldError -> {
                String field = fieldError.getField();
                String message = fieldError.getDefaultMessage();
                errorMap.put(field, message);
            }));
        }

        log.warn("catch exception : {}\r\n 参数校验不通过: {} \r\n exception: ", e.getMessage(), errorMap, e);

        ResponseResult<Object> responseResult = new ResponseResult<>(CommonCode.INVALID_PARAM, errorMap);

        return responseResult;
    }

    // 参数校验不通过异常捕获
    @ExceptionHandler({ConstraintViolationException.class})
    public ResponseResult<Object> exception(ConstraintViolationException e) {

        Set<ConstraintViolation<?>> constraintViolations = e.getConstraintViolations();
        HashMap<String, String> errorMap = new HashMap<>();

        if (constraintViolations != null && constraintViolations.size() > 0) {
            constraintViolations.forEach((constraintViolation) -> {
                PathImpl propertyPath = (PathImpl) constraintViolation.getPropertyPath();
                String field = propertyPath.getLeafNode().getName();
                String message = constraintViolation.getMessage();
                errorMap.put(field, message);
            });
        }

        log.warn("catch exception : {}\r\n 参数校验不通过: {} \r\n exception: ", e.getMessage(), errorMap, e);

        ResponseResult<Object> responseResult = new ResponseResult<>(CommonCode.INVALID_PARAM, errorMap);

        return responseResult;
    }

    // 不可预知异常捕获
    @ExceptionHandler(Exception.class)
    public ResponseResult<Object> exception(Exception e) {

        log.error("catch exception : {}\r\n exception: ", e.getMessage(), e);

        if (exceptionsMap == null) {
            exceptionsMap = builder.build();
        }

        final ResultCode resultCode = exceptionsMap.get(e.getClass());
        final ResponseResult<Object> responseResult;
        if (resultCode != null) {
            responseResult = new ResponseResult<>(resultCode);
        } else {
            if ("AccessDeniedException".equals(e.getClass().getSimpleName())) {
                responseResult = new ResponseResult<>(CommonCode.NO_ACCESS);
            } else {
                responseResult = new ResponseResult<>(CommonCode.SERVER_ERROR);
            }
        }
        return responseResult;
    }

    // 可预知异常捕获
    @ExceptionHandler(CustomException.class)
    public ResponseResult<Object> customException(CustomException e) {

        log.error("catch exception : {}\r\n exception: ", e.getMessage(), e);

        return new ResponseResult<>(e.getResultCode());
    }

//    // 无权限操作异常捕获
//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseResult<Object> accessDeniedException(HttpServletRequest request, AccessDeniedException e) {
//        log.warn("非法请求 : url={}  user = {}", request.getRequestURI(), request.getUserPrincipal());
//        return new ResponseResult<>(CommonCode.NO_ACCESS);
//    }

}
