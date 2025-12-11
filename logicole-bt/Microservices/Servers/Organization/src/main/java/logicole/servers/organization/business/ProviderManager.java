package logicole.servers.organization.business;

import logicole.common.datamodels.organization.Provider;
import logicole.common.datamodels.organization.ProviderRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.organization.dao.ProviderDao;

import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ProviderManager extends BaseManager {

    @Inject
    private ProviderDao providerDao;
    @Inject
    private OrganizationManager organizationManager;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  providerDao;
    }

    public Provider saveProvider(Provider provider) {
        if (provider != null) {
            if (StringUtil.isEmptyOrNull(provider.getId())) {
                provider = providerDao.insert(provider);
            } else {
                provider = providerDao.update(provider);
                organizationManager.updateProviderReferences(provider.getRef());
            }
        }
        return provider;
    }

    public Provider findProviderById(String id) {
        return providerDao.findById(id);
    }

    public List<Provider> getAllProviders() {
        return this.providerDao.findAll();
    }

    public List<Provider> getFinancialServiceProviders() {
        return this.providerDao.getFinancialServiceProviders();
    }


    public void deleteProvider(String providerId) {
        this.providerDao.deleteById(providerId);
    }

    public boolean hasProviderTypeBeenUsed(String providerType) {
        return providerDao.hasProviderTypeBeenUsed(providerType);
    }

    public List<ProviderRef> getProviderRefsByType(String providerType) {
        return this.providerDao.getProvidersByType(providerType).stream().map(Provider::getRef).collect(Collectors.toList());
    }


}
