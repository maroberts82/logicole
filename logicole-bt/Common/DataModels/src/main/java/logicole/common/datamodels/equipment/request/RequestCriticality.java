package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestCriticality extends PersistedEntity {

    public ServiceAgency serviceAgency = new ServiceAgency();
    public List<CriticalCodes> criticalCodes = new ArrayList<>();

}
