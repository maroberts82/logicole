package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpactArea {
    public String id;
    public ZoneRef zoneRef;
    public String pointOfContact;
    @LcJsonFormatDate
    public Date date;
}
