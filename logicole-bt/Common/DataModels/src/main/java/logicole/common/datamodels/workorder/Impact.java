package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;
import java.util.List;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Impact {

    @BsonProperty
    public String id;
    public ImpactTypeRef typeRef;
    public ImpactReasonRef reasonRef;
    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date endDate;
    public List<ImpactArea> impactAreas;
    public List<ImpactOccupant> impactOccupants;
}
