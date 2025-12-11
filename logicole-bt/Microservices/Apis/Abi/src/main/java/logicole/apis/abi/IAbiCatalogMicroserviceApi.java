package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/catalog")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiCatalogMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/adjustEcriEquipmentCount")
    int adjustEcriEquipmentCount(@QueryParam("ecriGuid") String ecriGuid, @QueryParam("adjustment") Integer adjustment);

    @POST
    @Path("/findByEHRSearchCriteria")
    List<AbiCatalogRecord> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria);

    @POST
    @Path("/syncEquipmentRecordCounts")
    List<String> syncEquipmentRecordCounts(Map<String, Integer> ecriProductCounts);

    @GET
    @Path("/getAbiCatalogRecordByEnterpriseProductIdentifier")
    AbiCatalogRecord getAbiCatalogRecordByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier")  String enterpriseProductIdentifier);

    @GET
    @Path("/updateAbiCatalogEnterpriseProductIdentifier")
    int updateAbiCatalogEnterpriseProductIdentifier(@QueryParam("oldEnterpriseProductIdentifier")  String oldEnterpriseProductIdentifier, @QueryParam("newEnterpriseProductIdentifier")  String newEnterpriseProductIdentifier);

    @POST
    @Path("/updateCriticalItemCategoryRefs")
    void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref);

    @GET
    @Path("/findByEcriGuid")
    AbiCatalogRecord findByEcriGuid(@QueryParam("ecriGuid") String ecriGuid);
}
