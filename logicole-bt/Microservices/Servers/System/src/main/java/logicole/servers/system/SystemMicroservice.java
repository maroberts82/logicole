package logicole.servers.system;

import logicole.apis.system.ISystemMicroserviceApi;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.VersionInformation;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.system.InitializationRoutine;
import logicole.common.datamodels.system.NewIdValue;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.system.*;
import logicole.common.datamodels.system.frequency.Frequency;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.AuthoritativeSourceManager;
import logicole.servers.system.business.SystemConfigurationManager;
import logicole.servers.system.business.SystemManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class SystemMicroservice extends Microservice implements ISystemMicroserviceApi {

    @Inject
    private SystemManager systemManager;
    @Inject
    private SystemConfigurationManager systemConfigurationManager;
    @Inject
    private AuthoritativeSourceManager authoritativeSourceManager;

    public SystemMicroservice() {
        super("System");
    }

    @PostConstruct
    protected void postConstruct() {
        this.manager = systemManager;
    }

    @Override
    public NewIdValue getNextUniqueId(EUniqueIdType uniqueIdType) {
        return systemManager.getNewUniqueId(uniqueIdType);
    }

    @Override
    public VersionInformation getDatabaseVersionInformation() {
        return systemManager.getDatabaseVersionInformation();
    }

    @Override
    public EmailMessage getTestEmailMessage(String emailId) {
        return systemManager.getTestEmailMessage(emailId);
    }

    @Override
    public Map<String, InitializationRoutine> getInitializationRoutines() {
        return systemManager.getInitializationRoutines();
    }

    @Override
    public void recordInitializationResults(List<InitializationRoutine> initializationRoutines) {
        systemManager.recordInitializationResults(initializationRoutines);
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return systemConfigurationManager.getAllConfigurations();
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return systemConfigurationManager.addUpdateConfiguration(configuration);
    }

    @Override
    public Configuration getConfiguration(String id) {
        return systemConfigurationManager.getConfiguration(id);
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return systemConfigurationManager.getConfigurationByName(name);
    }

    @Override
    public List<AuthoritativeSource> getAllAuthoritativeSources() {
        return authoritativeSourceManager.getAllAuthoritativeSources();
    }

    @Override
    public List<AuthoritativeSourceRef> getAllAuthoritativeSourceRefs() {
        return authoritativeSourceManager.getAllAuthoritativeSourceRefs();
    }

    @Override
    public AuthoritativeSource getAuthoritativeSourceById(String id) {
        return authoritativeSourceManager.getAuthoritativeSourceById(id);
    }

    @Override
    public AuthoritativeSourceRef getAuthoritativeSourceRefById(String id) {
        return authoritativeSourceManager.getAuthoritativeSourceRefById(id);
    }

    @Override
    public AuthoritativeSource getAuthoritativeSourceByCode(String code) {
        return authoritativeSourceManager.getAuthoritativeSourceByCode(code);
    }

    @Override
    public AuthoritativeSourceRef getAuthoritativeSourceRefByCode(String code) {
        return authoritativeSourceManager.getAuthoritativeSourceRefByCode(code);
    }

    @Override
    public AuthoritativeSource updateAuthoritativeSourceName(String id, String name) {
        return authoritativeSourceManager.updateAuthoritativeSourceName(id, name);
    }

    @Override
    public AuthoritativeSource addDataCategoryToAuthoritativeSource(String id, String dataCategory) {
        return authoritativeSourceManager.addDataCategoryToAuthoritativeSource(id, dataCategory);
    }

    @Override
    public AuthoritativeSource removeDataCategoryFromAuthoritativeSource(String id, String dataCategory) {
        return authoritativeSourceManager.removeDataCategoryFromAuthoritativeSource(id, dataCategory);
    }

    @Override
    public AuthoritativeSource updateAuthoritativeSourceScopeNodeRefs(String id, List<OrganizationRef> scopeNodeRefs) {
        return authoritativeSourceManager.updateAuthoritativeSourceScopeNodeRefs(id, scopeNodeRefs);
    }

    @Override
    public void deleteAuthoritativeSource(String id) {
        authoritativeSourceManager.deleteAuthoritativeSource(id);
    }

    @Override
    public Frequency addFrequency(Frequency frequency) {
        return systemManager.addFrequency(frequency);
    }

    @Override
    public Frequency updateFrequency(Frequency frequency) {
        return systemManager.updateFrequency(frequency);
    }

    @Override
    public void loadFrequency(Frequency frequency) {
        systemManager.loadFrequency(frequency);
    }

    @Override
    public void deleteFrequency(Frequency frequency) {
        systemManager.deleteFrequency(frequency);
    }

    @Override
    public void deleteFrequencyById(String frequencyId) {
        systemManager.deleteFrequency(frequencyId);
    }

    @Override
    public List<FrequencyRef> getAllFrequencyRefs() {
        return systemManager.getAllFrequencyRefs();
    }

    @Override
    public Frequency getFrequencyById(String id) {
        return systemManager.getFrequencyById(id);
    }

    @Override
    public Frequency getFrequencyByName(String frequency) {
        return systemManager.getFrequencyByName(frequency);
    }

    @Override
    public void loadAuthoritativeSource(AuthoritativeSource authoritativeSource) {
        authoritativeSourceManager.loadAuthoritativeSource(authoritativeSource);
    }

    @Override
    public void updateEnumCollections() {
        systemManager.updateEnumCollections();
    }

}
