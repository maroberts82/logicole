package logicole.common.datamodels.asset.management;

import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;

public class ConditionInformation {
    @LcJsonFormatDate
    public Date installDate;
    public String serviceStatus;
    @LcJsonFormatDate
    public Date upgradeDate; // TODO not sure where/whether this is in DMLSS? #dmlss
    public Integer lifeExpectancyInYears; // TODO: for RPIE only?
    @BsonIgnore
    public Integer ageInYears; // calculated element
    @BsonIgnore
    public Integer lifeRemainingInYears; // calculated element
    public boolean isAssessmentRequired;
    public List<Assessment> assessments;
}
