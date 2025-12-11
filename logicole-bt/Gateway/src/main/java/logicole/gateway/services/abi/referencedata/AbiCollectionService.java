package logicole.gateway.services.abi.referencedata;

import logicole.apis.abi.referencedata.IAbiCollectionMicroserviceApi;
import logicole.common.datamodels.abi.collection.CollectionInfo;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.gateway.common.BaseGatewayService;
import org.jboss.resteasy.specimpl.ResponseBuilderImpl;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@ApplicationScoped
public class AbiCollectionService extends BaseGatewayService<IAbiCollectionMicroserviceApi> {

    public AbiCollectionService() {
        super("AbiCollection");
    }


    public List<String> getCollectionList() {
        return microservice.getCollectionList();
    }

    public CollectionInfo getCollectionInfo(@QueryParam("collectionName") String collectionName) {
        return microservice.getCollectionInfo(collectionName);
    }

    public Long getRecordCountForCollection(@QueryParam("collectionName") String collectionName) {
        return microservice.getRecordCountForCollection(collectionName);
    }

    public String getCollectionData(@QueryParam("collectionName") String collectionName,
                                    String collectionQueryObject) {
        return microservice.getCollectionData(collectionName, collectionQueryObject);
    }

    public Response downloadCollectionData(@QueryParam("collectionName") String collectionName) throws IOException {
        byte[] bytes = microservice.getDownloadCollectionData(collectionName);

        Response.ResponseBuilder responseBuilder = new ResponseBuilderImpl();
        responseBuilder
                .header("Content-Disposition", "attachment; filename=" + collectionName + ".tsv")
                .header("Content-Length", bytes.length)
                .header("Content-Encoding", StandardCharsets.UTF_8)
                .header("Access-Control-Expose-Headers", "Content-Disposition,Content-Type")
                .header("Content-Type", "text/tab-separated-values");

        responseBuilder.entity(bytes);
        responseBuilder = responseBuilder.status(Response.Status.OK);

        return responseBuilder.build();
    }

    public Long deleteCollectionRecord(@QueryParam("collectionName") String collectionName, @QueryParam("recordId") String recordId) {
        return microservice.deleteCollectionRecord(collectionName, recordId);
    }

    public CollectionValidationResult validateBeforeUpsert(@QueryParam("collectionName") String collectionName, String recordToUpdateJson) {
        return microservice.validateBeforeUpsert(collectionName, recordToUpdateJson);
    }

    public Long upsertCollectionRecord(@QueryParam("collectionName") String collectionName, String recordToUpdateJson) {
        return microservice.upsertCollectionRecord(collectionName, recordToUpdateJson);
    }
}
