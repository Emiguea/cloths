package com.cloths.management.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {
    
    String module() default "";
    
    String businessType() default "";
    
    String operationType() default "";
    
    String description() default "";
}
