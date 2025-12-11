package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;


@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectCode extends PersistedEntity implements IReferencedData {
    public String code;
    public String description;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public ProjectCodeRef getRef() {
        ProjectCodeRef ref = new ProjectCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.description = description;
        return ref;
    }
}