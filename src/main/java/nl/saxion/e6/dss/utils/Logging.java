package nl.saxion.e6.dss.utils;

import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.*;

/**
 * Definition of the <code>Logging</code> interceptor binding.
 *
 * @author Jaap.Reitsma
 *
 */
@Inherited
@InterceptorBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Logging {

}
