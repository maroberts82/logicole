package logicole.servers.organization.business;

import logicole.common.datamodels.organization.BusinessServiceDefinition;
import logicole.common.datamodels.organization.EEngagementModel;
import logicole.common.datamodels.organization.EngagementModelDefinition;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.organization.dao.BusinessServiceDefinitionDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@ApplicationScoped
public class BusinessServiceDefinitionManager extends BaseManager {

    @Inject
    private BusinessServiceDefinitionDao businessServiceDao;


    public BusinessServiceDefinition addBusinessServiceDefinition(BusinessServiceDefinition businessService) {
        return businessServiceDao.insert(businessService);
    }

    public BusinessServiceDefinition updateBusinessServiceDefinition(BusinessServiceDefinition businessService) {
        return businessServiceDao.update(businessService);
    }

    public BusinessServiceDefinition getBusinessServiceDefinition(String businessServiceId) {
        return businessServiceDao.findById(businessServiceId);
    }


    public void deleteBusinessServiceDefinition(String id) {
        businessServiceDao.deleteById(id);
    }

    // TODO add update
    public BusinessServiceDefinition updateRoles(String businessServiceId, EEngagementModel engagementModel, List<RoleRef> roleRefs) {
        return businessServiceDao.updateRoles(businessServiceId, engagementModel, roleRefs);
    }

    public List<RoleRef> getBusinessServiceDefinitionRoleRefs(String businessServiceDefinitionId, EEngagementModel engagementModel) {
        List<RoleRef> roleRefs = new ArrayList<>();
        BusinessServiceDefinition businessServiceDefinition = businessServiceDao.findById(businessServiceDefinitionId);
        if (Objects.nonNull(businessServiceDefinition) && Objects.nonNull(businessServiceDefinition.engagementModelDefinitions)) {
            Optional<EngagementModelDefinition> definition = businessServiceDefinition.engagementModelDefinitions.stream()
                    .filter(t -> t.eEngagementModel.equals(engagementModel)).findFirst();
                    if (definition.isPresent()) {
                        roleRefs = definition.get().roleRefs;
                     }
        }
        return roleRefs;

    }

    // TODO limit to users 'scope' of services...?
    public List<BusinessServiceDefinition> getAllBusinessServiceDefinitions() {
        return businessServiceDao.findAll();
    }

}
