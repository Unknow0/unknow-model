package unknow.model.test;

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(TestsAnn.class)
public @interface TestAnn {
	String value();

	int intValue() default 0;
	
	TestEnum enumValue() default TestEnum.A;

	Class<?> clazz() default TestAnn.class;
}
