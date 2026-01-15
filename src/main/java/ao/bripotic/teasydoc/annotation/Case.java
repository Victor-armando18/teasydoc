package ao.bripotic.teasydoc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Case {

    String code();
    String title() default "";
    Type type();
    String input();
    String expectedResult();
    Rule[] rules() default {};

    enum Type {
        FUNCTIONAL, ERROR
    }

}