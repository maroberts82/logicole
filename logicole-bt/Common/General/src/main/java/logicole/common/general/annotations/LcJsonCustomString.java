package logicole.common.general.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import logicole.common.general.util.CustomStringSerializer;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonSerialize(using=CustomStringSerializer.class)
public  @interface LcJsonCustomString {
	public static final String TITLE_CASE = "titleCase";
	public static final String UPPER_CASE = "upperCase";
	public static final String LOWER_CASE = "lowerCase";

	public String value() default TITLE_CASE;
}
