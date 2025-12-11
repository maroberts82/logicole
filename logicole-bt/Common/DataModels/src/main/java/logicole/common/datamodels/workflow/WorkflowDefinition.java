package logicole.common.datamodels.workflow;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowDefinition extends PersistedEntity implements IReferencedData {
    public String name;
    public String microservice;
    public boolean isCurrent; // used to simplify retrieval. Other versions will be false.
    public List<OrganizationRef> organizationRefs = new ArrayList<>();
    public String version;
    public String holdProcessor;
    public List<WorkflowStepDefinition> steps = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public WorkflowDefinitionRef getRef() {
        WorkflowDefinitionRef ref = new WorkflowDefinitionRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }
}
