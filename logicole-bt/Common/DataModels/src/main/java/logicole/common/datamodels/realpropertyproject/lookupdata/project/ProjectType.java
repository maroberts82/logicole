package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import org.bson.codecs.pojo.annotations.BsonIgnore;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.RequirementTypeRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectType extends PersistedEntity implements IReferencedData {

    public String type;
    public Boolean isRpir;
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public ProjectTypeRef getRef() {
    	ProjectTypeRef ref = new ProjectTypeRef();
        ref.id = getId();
        ref.type = type;
        return ref;
    }
}
