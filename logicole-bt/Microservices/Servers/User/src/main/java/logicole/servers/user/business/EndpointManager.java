package logicole.servers.user.business;

import logicole.common.datamodels.user.Endpoint;
import logicole.servers.user.dao.EndpointDao;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;

@ApplicationScoped
public class EndpointManager {

    @Inject
    private EndpointDao endpointDao;

    public List<Endpoint> getAllEndpoints() {
        return endpointDao.findAll();
    }

    public List<Endpoint> getAllEndpointsNotCached() {
        return endpointDao.findAll();
    }

    public Boolean doesEndpointExistByBusinessMethod(@NotNull String businessMethod) {
        List<Endpoint> endpoints = endpointDao.findByName(businessMethod);

        return !(endpoints == null || endpoints.isEmpty());
    }

    public Endpoint createEndpoint(Endpoint endpoint) {
        return endpointDao.insert(endpoint);
    }

    public Endpoint saveEndpoint(Endpoint endpoint) {
        Endpoint updatedEndpoint = null;
        Endpoint persistedEndpoint = endpointDao.findById(endpoint.getId());

        if (persistedEndpoint != null) {
            persistedEndpoint.businessMethod = endpoint.businessMethod;
            persistedEndpoint.logMessage = endpoint.logMessage;
            persistedEndpoint.userMessage = endpoint.userMessage;
            persistedEndpoint.functionalArea = endpoint.functionalArea;
            persistedEndpoint.saveResultInHistory = endpoint.saveResultInHistory;
            persistedEndpoint.saveParamtersInHistory = endpoint.saveParamtersInHistory;
            updatedEndpoint = endpointDao.update(persistedEndpoint);
        }

        return updatedEndpoint;
    }

    public Boolean deleteEndpoint(String id) {
        endpointDao.deleteById(id);
        return true;
    }

}
