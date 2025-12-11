package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogNote extends Note {
    public String associatedRecordId;
}

