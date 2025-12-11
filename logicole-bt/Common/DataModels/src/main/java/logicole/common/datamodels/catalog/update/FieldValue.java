package logicole.common.datamodels.catalog.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.lang.reflect.Field;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FieldValue {
    public String fieldName;
    public String fieldType; // 'number', 'string', 'boolean', or 'object'
    public String value;

}


