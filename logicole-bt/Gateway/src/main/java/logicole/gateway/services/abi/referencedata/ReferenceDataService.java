package logicole.gateway.services.abi.referencedata;

import logicole.apis.abi.referencedata.IReferenceDataMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.QueryParam;

@ApplicationScoped
public class ReferenceDataService extends BaseGatewayService<IReferenceDataMicroserviceApi> {

    public ReferenceDataService() {
        super("Abi");
    }

    public CriticalItemCategoryRef getCriticalItemCategoryByUnspscCode(@QueryParam("unspscCode") Integer unspscCode) {
        return microservice.getCriticalItemCategoryByUnspscCode(unspscCode);
    }
}
