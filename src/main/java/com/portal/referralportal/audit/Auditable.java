package com.portal.referralportal.audit;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Auditable {
    String action();
    /**
     * Either the entity class simple name (ReferralProgram) OR fully-qualified class name.
     */
    String entity();
    /**
     * Name of the method parameter which contains the entity id (optional).
     */
    String idParam() default "";
    /**
     * Whether to record before data snapshot (if true we try to load existing entity)
     */
    boolean captureBefore() default true;
}
