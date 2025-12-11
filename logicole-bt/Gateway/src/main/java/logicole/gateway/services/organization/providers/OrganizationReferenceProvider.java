package logicole.gateway.services.organization.providers;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.FatalProcessingException;
import logicole.gateway.services.organization.IOrgProvider;
import logicole.gateway.services.organization.OrganizationService;

import javax.inject.Inject;
import java.util.List;

public abstract class OrganizationReferenceProvider implements IOrgProvider {

    @Inject
    private OrganizationService organizationService;

    @Override
    public OrganizationRef provide(List<String> parameters) {

        if (parameters.isEmpty()) {
            throw new FatalProcessingException("Wrong number of parameters passed");
        } else {
            String organizationId = parameters.get(0);

            return organizationService.getOrganizationRefById(organizationId);
        }
    }
}

