package com.plagiarism.handler;

import com.plagiarism.annotation.ValidParam;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

@Component
public class ValidParamHandler {

    /**
     * 参数校验处理
     */
    public static void validateParam(Object obj, String paramName) throws Exception {
        Class<?> clazz = obj.getClass();
        Field field = findFieldByValue(clazz, obj);

        if (field != null) {
            field.setAccessible(true);
            Object value = field.get(obj);

            if (value instanceof String) {
                String strValue = (String) value;
                if (strValue != null && !strValue.trim().isEmpty()) {
                    // 执行自定义校验逻辑
                    // 这里可以根据需要添加更多的校验规则
                    if (strValue.length() > 1000) {
                        throw new Exception(paramName + "长度不能超过1000个字符");
                    }
                }
            }
        }
    }

    /**
     * 查找值为指定值的字段
     */
    private static Field findFieldByValue(Class<?> clazz, Object value) {
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object fieldValue = field.get(null);
                if (fieldValue != null && fieldValue.equals(value)) {
                    return field;
                }
            } catch (IllegalAccessException e) {
                // 忽略异常
            }
        }
        return null;
    }

    /**
     * 处理注解中的payload
     */
    public static List<String> extractPayload(Class<?> clazz, Class<? extends Payload> payloadType) {
        List<String> messages = new ArrayList<>();

        for (Field field : clazz.getDeclaredFields()) {
            ValidParam validParam = field.getAnnotation(ValidParam.class);
            if (validParam != null) {
                // 这里可以添加基于注解的校验逻辑
                messages.add(validParam.message());
            }
        }

        return messages;
    }
}