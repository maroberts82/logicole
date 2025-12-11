package logicole.common.datamodels.space;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.space.lookupdata.HazardTypeRef;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RoomHazard {
    public HazardTypeRef hazardTypeRef;
    public String comments;

}
