package logicole.common.datamodels.space.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class FloorPlanConversionHistory {
    public Date conversionDate;
    public String outputFileName;
}
