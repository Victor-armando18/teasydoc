package ao.bripotic.teasydoc.annotation;

import java.lang.annotation.*;

/**
 * The {@code @TestDetails} annotation is used to specify all details about a unit test
 *
 * @author <a href="https://linkedin.com/in/victor-fparmando">Victor Armando</a>
 * @since 2025
 * @version 1.0.0
 *
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TestDetails {

    TestType type();
    String description() default "";
    Layer layer();
    String startedIn();
    String endedIn() default "";
    String writer();

    //Class<?> _autoLoad() default EnableTeasydoc.class;
}