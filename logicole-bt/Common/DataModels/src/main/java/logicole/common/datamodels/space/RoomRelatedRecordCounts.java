package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class RoomRelatedRecordCounts {
    public long assetCount = 0;
    public long facilityCount = 0;
    public long floorCount = 0;
    public long projectCount = 0;
    public long requirementCount = 0;
    public long spaceCount = 0;
    public long workOrderCount = 0;
}
