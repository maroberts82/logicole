package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RoleOfCare extends PersistedEntity {
    public String role;
    public String description;
    public boolean isAfUnique;
}