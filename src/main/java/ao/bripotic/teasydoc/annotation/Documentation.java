package ao.bripotic.teasydoc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Documentation {

    /**
     * Get the documentation reference number
     * @return number
     */
    String ref();
    String version() default "";

}