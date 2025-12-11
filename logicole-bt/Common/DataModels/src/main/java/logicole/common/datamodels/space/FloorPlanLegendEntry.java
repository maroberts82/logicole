package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.space.lookupdata.EFillPattern;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class FloorPlanLegendEntry {
    public String roomNumber;
    public String key;
    public String color;
    public EFillPattern pattern;
}
