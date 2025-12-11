package logicole.common.datamodels.report;

import java.lang.reflect.Method;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MethodInfo {
	public Method method;
	public Object serviceObject;
}
