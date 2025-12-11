package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Assessment {
    @LcJsonFormatDate
    public Date installDate;
    public Integer lifeExpectancyInYears;
    public boolean isAssessmentRequired;
    public String assessingOrganization;  // Where does this data come from and managed?
    public String pointOfContact;  // Eventually change this to a PoCRef once it's ready
    public ECondition condition;
    public Date conditionDeterminationDate;
    public String relatedCause; // Enum or new collection?
    public Float lifeUsed;
    public String conditionObservations;
    public String conditionRecommendations;
    @LcJsonFormatDate
    public Date createdDate;
    public String createdBy;
    public List<Note> notes = new ArrayList<>();    //  TODO:  does this belong here? // in DMLSS, notes are linked to the RPIE itself, but not to RPIE-condition specifically
}
