package logicole.servers.organization;

import logicole.apis.organization.IOrganizationHierDataMicroserviceApi;
import logicole.common.datamodels.general.EHDataType;
import logicole.common.datamodels.general.HierData;
import logicole.common.servers.servers.Microservice;
import logicole.servers.organization.business.OrganizationHierDataManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class OrganizationHierDataMicroservice extends Microservice<OrganizationHierDataManager> implements IOrganizationHierDataMicroserviceApi {
    @Inject
    private OrganizationHierDataManager organizationHierDataManager;

    public OrganizationHierDataMicroservice() {
        super("Organization Hier Data");
    }

    @PostConstruct
    public void postConstruct() {
        manager = organizationHierDataManager;
    }

    public <T> void setHierDataValue(String nodeId, EHDataType dataType, T t) {
        organizationHierDataManager.setHierDataValue(nodeId, dataType, t);
    }

    @Override
    public void setHierDataRawValue(String nodeId, EHDataType dataType, String jsonValue) {
        organizationHierDataManager.setHierDataRawValue(nodeId, dataType, jsonValue);
    }

    @Override
    public void clearData(String nodeId, EHDataType dataType) {
        organizationHierDataManager.clearHierData(nodeId, dataType);
    }

    @Override
    public HierData getHierData(String nodeId, EHDataType dataType) {
        HierData hierData = organizationHierDataManager.getHierData(nodeId, dataType);
        return hierData;
    }

    @Override
    public String getHierDataRawValue(String nodeId, EHDataType dataType) {
        return organizationHierDataManager.getHierDataRawValue(nodeId, dataType);
    }

    @Override
    public void removeHierData(String nodeId, EHDataType dataType) {
        organizationHierDataManager.removeHierData(nodeId, dataType);
    }
}
