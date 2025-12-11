package logicole.common.datamodels.equipment.workflow.definition;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.equipment.workflow.process.ReviewResult;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowDefinition extends PersistedEntity implements IReferencedData {

    public String name;
    public String service;
    public List<WorkflowLevelDefinition> levelDefinitions;
    public String version;
    @LcJsonFormatDate
    public Date dateCreated;
    @LcJsonFormatDate
    public Date dateUpdated;
    @LcJsonFormatDate
    public Date effectiveDate;
    public List<ReviewResult> reviewResponses;
    public String updatedBy;
    public boolean active;


    @Override
    @BsonIgnore
    @JsonIgnore
    public WorkflowDefinitionRef getRef() {
        WorkflowDefinitionRef ref = new WorkflowDefinitionRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

    public WorkflowLevelDefinition getLevel(int levelId) {
        return levelDefinitions.get(levelId);
    }
}