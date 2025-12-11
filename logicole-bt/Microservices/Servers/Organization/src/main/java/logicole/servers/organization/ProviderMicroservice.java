package logicole.servers.organization;

import logicole.apis.organization.IProviderMicroserviceApi;
import logicole.common.datamodels.organization.Provider;
import logicole.common.datamodels.organization.ProviderRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.organization.business.ProviderManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ProviderMicroservice extends Microservice implements IProviderMicroserviceApi {

    @Inject
    private ProviderManager providerManager;

    public ProviderMicroservice() {
        super("Organization Provider");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = providerManager;
    }

    @Override
    public Provider findProviderById(String id) {
        return providerManager.findProviderById(id);
    }

    @Override
    public List<Provider> getAllProviders() {
        return providerManager.getAllProviders();
    }

    @Override
    public List<Provider> getFinancialServiceProviders() {
        return providerManager.getFinancialServiceProviders();
    }

    @Override
    public Provider saveProvider(Provider provider) {
        return providerManager.saveProvider(provider);
    }

    @Override
    public void deleteProvider(String providerId) {
        providerManager.deleteProvider(providerId);
    }

    @Override
    public boolean hasProviderTypeBeenUsed(String providerType) {
        return providerManager.hasProviderTypeBeenUsed(providerType);
    }

    @Override
    public List<ProviderRef> getProviderRefsByType(String providerType) {
        return providerManager.getProviderRefsByType(providerType);
    }

}
