package logicole.servers.assemblage;

import logicole.common.crossservice.workflow.BaseWorkflowMicroservice;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AssemblageWorkflowMicroservice extends BaseWorkflowMicroservice<AuthoritativeAssemblage> {

    public AssemblageWorkflowMicroservice() {
        super("Assemblage Staging Workflow");
    }

    @PostConstruct
    public void postConstruct() {
        this.setDatabaseInfo("assemblage", "AuthoritativeAssemblageStaging", AuthoritativeAssemblage.class);
    }
}
