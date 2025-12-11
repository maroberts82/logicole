package logicole.common.general.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import logicole.common.general.annotations.LcJsonCustomString;
import logicole.common.general.util.string.StringUtil;

import java.io.IOException;

public class CustomStringSerializer  extends StdSerializer<String> implements ContextualSerializer{
	private static final long serialVersionUID = 1L;
	
	private String stringStyle;

	public CustomStringSerializer() {
		this(null);
	}
	
	public CustomStringSerializer(Class<String> t) {
		super(t);
	}

	@Override
	public void serialize(String value, JsonGenerator gen, SerializerProvider arg2) throws IOException {
		if ( LcJsonCustomString.TITLE_CASE.equalsIgnoreCase(stringStyle) )
			gen.writeString(StringUtil.toDisplayCase(value));
		else
		if ( LcJsonCustomString.UPPER_CASE.equalsIgnoreCase(stringStyle) )
			gen.writeString(value.toUpperCase());
		else
		if ( LcJsonCustomString.LOWER_CASE.equalsIgnoreCase(stringStyle) )
			gen.writeString(value.toLowerCase());
		else
			gen.writeString(value);
	}

	@Override
	public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property)
			throws JsonMappingException {
		LcJsonCustomString stringAnno =  property.getMember().getAnnotation(LcJsonCustomString.class);
		stringStyle = stringAnno.value();
		return this;
	}

}
