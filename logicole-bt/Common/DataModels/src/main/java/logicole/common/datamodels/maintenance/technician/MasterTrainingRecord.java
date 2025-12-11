package logicole.common.datamodels.maintenance.technician;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterTrainingRecord extends PersistedEntity implements IReferencedData {

    public String courseNumber;
    public String courseTitle;
    public OrganizationRef managedByNodeRef;
    public String conductedBy;
    public String courseLength;
    public String courseLengthType;
    public String courseType;
    public String continuingEducationUnit;
    public String courseDescription;

    @Override
    @BsonIgnore
    @JsonIgnore
    public MasterTrainingRecordRef getRef() {
        MasterTrainingRecordRef ref = new MasterTrainingRecordRef();
        ref.id = getId();
        ref.courseNumber = courseNumber;
        ref.courseTitle = courseTitle;
        return ref;
    }

}
