package logicole.gateway.services.abi.referencedata;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi")
public class ReferenceDataRestApi extends ExternalRestApi<ReferenceDataService> {

    @GET
    @Path("/getCriticalItemCategoryByUnspscCode")
    public CriticalItemCategoryRef getCriticalItemCategoryByUnspscCode(@QueryParam("unspscCode") Integer unspscCode) {
        return service.getCriticalItemCategoryByUnspscCode(unspscCode);
    }
}
