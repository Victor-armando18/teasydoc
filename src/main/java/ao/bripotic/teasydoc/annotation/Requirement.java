package ao.bripotic.teasydoc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Requirement {
    String code();
    Documentation doc() default @Documentation(ref = "");
    String description() default "";

//    Class<?> _autoLoad() default EnableTeasydoc.class;
}