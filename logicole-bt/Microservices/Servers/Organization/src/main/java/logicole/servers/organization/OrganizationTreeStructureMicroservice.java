package logicole.servers.organization;

import logicole.apis.organization.IOrganizationTreeStructureMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.organization.OrganizationTreeStructure;
import logicole.common.servers.servers.Microservice;
import logicole.servers.organization.business.OrganizationTreeStructureManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class OrganizationTreeStructureMicroservice extends Microservice<OrganizationTreeStructureManager>
        implements IOrganizationTreeStructureMicroserviceApi {

    @Inject
    private OrganizationTreeStructureManager organizationTreeStructureManager;

    public OrganizationTreeStructureMicroservice() {
        super("OrganizationTreeStructure");
    }

    @PostConstruct
    public void postConstruct(){
        manager = organizationTreeStructureManager;
    }

    @Override
    public List<OrganizationTreeStructure> getOrganizationTreeStructures(String orgId) {
        return organizationTreeStructureManager.getOrganizationTreeStructures(orgId);
    }

    @Override
    public OrganizationTreeStructure getOrganizationTreeStructure(String organizationTreeStructureId) {
        return organizationTreeStructureManager.getOrganizationTreeStructure(organizationTreeStructureId);
    }

    @Override
    public OrganizationTreeStructure createOrganizationTreeStructure(OrganizationTreeStructure organizationTreeStructure) {
        return organizationTreeStructureManager.createOrganizationTreeStructure(organizationTreeStructure);
    }

    @Override
    public OrganizationTreeStructure updateOrganizationTreeStructure(OrganizationTreeStructure organizationTreeStructure) {
        return organizationTreeStructureManager.updateOrganizationTreeStructure(organizationTreeStructure);
    }

    @Override
    public void deleteOrganizationTreeStructure(String organizationTreeStructureId) {
        organizationTreeStructureManager.deleteOrganizationTreeStructure(organizationTreeStructureId);
    }

}
