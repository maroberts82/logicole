package logicole.common.general.annotations;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.general.constants.DateAndTime;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DMLSS_TECH_DATE_TIME_PATTERN, timezone = DateAndTime.TIMEZONE)
public @interface LcDmlssFormatDateTime {

}
