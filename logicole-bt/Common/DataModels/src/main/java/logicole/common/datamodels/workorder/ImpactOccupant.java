package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;
import logicole.common.datamodels.space.OccupantRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ImpactOccupant {

    @BsonProperty
    public String id;
    public OccupantRef occupantRef;
    public String pointOfContact;
    @LcJsonFormatDate
    public Date date;
}
