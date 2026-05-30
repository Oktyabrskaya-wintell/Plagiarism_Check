package com.plagiarism.annotation;

import java.lang.annotation.*;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidParam {
    String message() default "参数校验失败";
    Class<?>[] groups() default {};
    Class<? extends jakarta.validation.ConstraintValidator<?, ?>>[] payload() default {};
}