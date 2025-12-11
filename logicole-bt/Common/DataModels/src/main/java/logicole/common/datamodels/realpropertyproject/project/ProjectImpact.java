package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectImpactReason;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectImpactType;
import logicole.common.datamodels.workorder.ImpactArea;
import logicole.common.datamodels.workorder.ImpactOccupant;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectImpact {
    @BsonProperty
    public String id;
    public EProjectImpactReason impactReason;
    public EProjectImpactType impactType;
    @LcJsonFormatDate
    public Date impactStartDate;
    @LcJsonFormatDate
    public Date impactEndDate;
    public List<ImpactArea> impactAreaList;
    public List<ImpactOccupant> impactOccupantList;
}
