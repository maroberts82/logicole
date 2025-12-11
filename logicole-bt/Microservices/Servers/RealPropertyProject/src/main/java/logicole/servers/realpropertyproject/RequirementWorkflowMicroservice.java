package logicole.servers.realpropertyproject;

import logicole.apis.realpropertyproject.IRealPropertyWorkflowMicroserviceApi;
import logicole.common.crossservice.workflow.BaseWorkflowMicroservice;
import logicole.common.datamodels.realpropertyproject.Requirement;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RequirementWorkflowMicroservice extends BaseWorkflowMicroservice<Requirement> implements IRealPropertyWorkflowMicroserviceApi{

    public RequirementWorkflowMicroservice() {
        super("Real Property Project Requirement Workflow");
    }

    @PostConstruct
    public void postConstruct() {
        this.setDatabaseInfo("realPropertyPlan", "Requirement", Requirement.class);
    }
 
}
