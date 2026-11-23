package pl.edu.pg.eti.kask.pzw.logging;

import jakarta.enterprise.util.Nonbinding;
import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a business operation on a resource, logged by {@link LogOperationInterceptor}. The first parameter of the
 * method has to identify the resource.
 */
@InterceptorBinding
@Inherited
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {

    /**
     * @return name of the operation written to the log
     */
    @Nonbinding
    String value() default "";

}
