package logicole.servers.organization;

import logicole.apis.organization.IBusinessServiceDefinitionMicroserviceApi;
import logicole.common.datamodels.organization.BusinessServiceDefinition;
import logicole.common.datamodels.organization.EEngagementModel;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.organization.business.BusinessServiceDefinitionManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class BusinessServiceDefinitionMicroservice extends Microservice<BusinessServiceDefinitionManager>
        implements IBusinessServiceDefinitionMicroserviceApi {

    @Inject
    private BusinessServiceDefinitionManager businessServiceDefinitionManager;

    public BusinessServiceDefinitionMicroservice() {
        super("BusinessServiceDefinition");
    }

    @PostConstruct
    public void postConstruct() {
        manager = businessServiceDefinitionManager;
    }

    @Override
    public BusinessServiceDefinition addBusinessServiceDefinition(BusinessServiceDefinition businessService) {
        return manager.addBusinessServiceDefinition(businessService);
    }

    @Override
    public BusinessServiceDefinition updateBusinessServiceDefinition(BusinessServiceDefinition businessService) {
        return manager.updateBusinessServiceDefinition(businessService);
    }

    @Override
    public BusinessServiceDefinition getBusinessServiceDefinition(String businessServiceId) {
        return manager.getBusinessServiceDefinition(businessServiceId);
    }

    @Override
    public void deleteBusinessServiceDefinition(String id) {
        manager.deleteBusinessServiceDefinition(id);

    }

    @Override
    public BusinessServiceDefinition updateRoles(String businessServiceDefinitionId, EEngagementModel engagementModel, List<RoleRef> roleRefs) {
        return manager.updateRoles(businessServiceDefinitionId, engagementModel, roleRefs);
    }

    @Override
    public List<RoleRef> getBusinessServiceDefinitionRoleRefs(String businessServiceDefinitionId, EEngagementModel engagementModel) {
        return manager.getBusinessServiceDefinitionRoleRefs(businessServiceDefinitionId, engagementModel);
    }

    @Override
    public List<BusinessServiceDefinition> getAllBusinessServiceDefinitions() {
        return manager.getAllBusinessServiceDefinitions();
    }
}
