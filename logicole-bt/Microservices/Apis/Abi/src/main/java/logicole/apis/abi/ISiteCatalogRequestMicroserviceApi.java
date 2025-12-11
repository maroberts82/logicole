package logicole.apis.abi;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/siteCatalogRequest")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISiteCatalogRequestMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getByMmcProductIdentifier")
    AbiCatalogStaging getByMmcProductIdentifier(@QueryParam("mmcProductIdentifier") int mmcProductIdentifier);

    @GET
    @Path("/getScriptProStagingRecord")
    AbiCatalogStaging getScriptProStagingRecord(@QueryParam("ndc") String ndc);

    @GET
    @Path("/getNewMmcProductIdentifier")
    Integer getNewMmcProductIdentifier(@QueryParam("oldMmcProductIdentifier") Integer oldMmcProductIdentifier);

    @GET
    @Path("/getByEnterpriseProductIdentifier")
    AbiCatalogStaging getByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/findByEnterpriseProductIdentifier")
    AbiCatalogRecord findByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);
}
