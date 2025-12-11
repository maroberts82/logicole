package logicole.servers.realpropertyproject;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

import logicole.apis.realpropertyproject.IProjectWorkflowMicroserviceApi;
import logicole.common.crossservice.workflow.BaseWorkflowMicroservice;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;

@ApplicationScoped
public class ProjectWorkflowMicroservice  extends BaseWorkflowMicroservice<RealPropertyProject> implements IProjectWorkflowMicroserviceApi{

    public ProjectWorkflowMicroservice() {
        super("RealPropertyProject");
    }

    @PostConstruct
    public void postConstruct() {
        this.setDatabaseInfo("realPropertyPlan", "RealPropertyProject", RealPropertyProject.class);
    }


}
