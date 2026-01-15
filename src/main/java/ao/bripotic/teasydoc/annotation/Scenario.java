package ao.bripotic.teasydoc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Scenario {
    String code();
    Type type();
    String title();
    Case[] cases() default {};

    enum Type {
        POSITIVE, NEGATIVE
    }
}