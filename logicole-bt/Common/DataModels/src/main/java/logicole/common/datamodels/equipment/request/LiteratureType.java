package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LiteratureType extends PersistedEntity {
    public String id;
    public String literatureTypeCd;
    public String literatureTypeTx;
}
