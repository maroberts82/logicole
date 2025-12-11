package logicole.servers.abi;

import logicole.apis.abi.referencedata.IReferenceDataMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.referencedata.ReferenceDataManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ReferenceDataMicroservice extends Microservice implements IReferenceDataMicroserviceApi {

    @Inject
    private ReferenceDataManager referenceDataManager;

    public ReferenceDataMicroservice() {
        super("Reference Data Microservice");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = referenceDataManager;
    }

    @Override
    public CriticalItemCategoryRef getCriticalItemCategoryByUnspscCode(Integer unspscCode) {
        return referenceDataManager.getCriticalItemCategoryByUnspscCode(unspscCode);
    }
}

