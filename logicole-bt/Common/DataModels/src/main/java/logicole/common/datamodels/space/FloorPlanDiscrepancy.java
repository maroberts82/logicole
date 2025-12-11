package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FloorPlanDiscrepancy extends PersistedEntity {
    public String floorId;
    public List<RoomDiscrepancy> roomDiscrepancies;
    public Boolean isCurrent;
    public Date discrepancyDate;
    public String discrepancyUser;
}
