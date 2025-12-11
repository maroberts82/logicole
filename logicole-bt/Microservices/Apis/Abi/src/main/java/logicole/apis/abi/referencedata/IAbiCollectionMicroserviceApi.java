package logicole.apis.abi.referencedata;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.collection.CollectionInfo;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

@Path("/collection")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiCollectionMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getCollectionList")
    List<String> getCollectionList();

    @GET
    @Path("/getCollectionInfo")
    CollectionInfo getCollectionInfo(@QueryParam("collectionName") String collectionName);

    @GET
    @Path("/getRecordCountForCollection")
    @Produces(MediaType.TEXT_PLAIN)
    Long getRecordCountForCollection(@QueryParam("collectionName") String collectionName);

    @POST
    @Path("/getCollectionData")
    @Produces(MediaType.TEXT_PLAIN)
    String getCollectionData(@QueryParam("collectionName") String collectionName,
                             String collectionQueryObject);

    @GET
    @Path("/getDownloadCollectionData")
    byte[] getDownloadCollectionData(@QueryParam("collectionName") String collectionName) throws IOException;

    @GET
    @Path("/deleteCollectionRecord")
    Long deleteCollectionRecord(@QueryParam("collectionName") String collectionName, @QueryParam("recordId") String recordId);

    @POST
    @Path("/validateBeforeUpsert")
    CollectionValidationResult validateBeforeUpsert(@QueryParam("collectionName") String collectionName, String recordToUpdateJson);

    @POST
    @Path("/upsertCollectionRecord")
    Long upsertCollectionRecord(@QueryParam("collectionName") String collectionName, String recordToUpdateJson);
}
