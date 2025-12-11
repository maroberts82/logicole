package logicole.gateway.services.abi.referencedata;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.collection.CollectionInfo;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.List;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi/collectionManager")
public class AbiCollectionRestApi extends ExternalRestApi<AbiCollectionService> {

    @GET
    @Path("/getCollectionList")
    public List<String> getCollectionList() {
        return service.getCollectionList();
    }

    @GET
    @Path("/getCollectionInfo")
    public CollectionInfo getCollectionInfo(@QueryParam("collectionName") String collectionName) {
        return service.getCollectionInfo(collectionName);
    }

    @GET
    @Path("/getRecordCountForCollection")
    @Produces(MediaType.TEXT_PLAIN)
    public Long service(@QueryParam("collectionName") String collectionName) {
        return service.getRecordCountForCollection(collectionName);
    }

    @POST
    @Path("/getCollectionData")
    @Produces(MediaType.TEXT_PLAIN)
    public String getCollectionData(@QueryParam("collectionName") String collectionName,
                                    String collectionQueryObject) {
        return service.getCollectionData(collectionName, collectionQueryObject);
    }

    @GET
    @Path("/deleteCollectionRecord")
    public Long deleteCollectionRecord(@QueryParam("collectionName") String collectionName, @QueryParam("recordId") String recordId) {
        return service.deleteCollectionRecord(collectionName, recordId);
    }

    @GET
    @Path("/downloadCollectionData")
    public Response downloadCollectionData(@QueryParam("collectionName") String collectionName) throws IOException {
        return service.downloadCollectionData(collectionName);
    }

    @POST
    @Path("/validateBeforeUpsert")
    public CollectionValidationResult validateBeforeUpsert(@QueryParam("collectionName") String collectionName, String recordToUpdateJson) {
        return service.validateBeforeUpsert(collectionName, recordToUpdateJson);
    }

    @POST
    @Path("/upsertCollectionRecord")
    public Long upsertCollectionRecord(@QueryParam("collectionName") String collectionName, String recordToUpdateJson) {
        return service.upsertCollectionRecord(collectionName, recordToUpdateJson);
    }
}
