package logicole.common.datamodels.catalog.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FieldUpdate {
    public FieldValue initialFieldValue;
    public FieldValue updatedFieldValue;
}
