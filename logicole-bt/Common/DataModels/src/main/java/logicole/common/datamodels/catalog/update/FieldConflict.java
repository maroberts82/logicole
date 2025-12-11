package logicole.common.datamodels.catalog.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FieldConflict extends FieldUpdate {
    public FieldValue databaseFieldValue;
}
