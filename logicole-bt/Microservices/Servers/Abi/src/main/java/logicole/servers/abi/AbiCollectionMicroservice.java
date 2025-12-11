package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.referencedata.IAbiCollectionMicroserviceApi;
import logicole.common.datamodels.abi.collection.CollectionInfo;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.referencedata.ABiCollectionManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class AbiCollectionMicroservice extends Microservice implements IAbiCollectionMicroserviceApi {
    @Inject
    private ABiCollectionManager aBiCollectionManager;

    public AbiCollectionMicroservice() {
        super("ABi Collection");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = aBiCollectionManager;
    }

    @Override
    @ApiOperation(value = "gets a list of collections available for editing.")
    public List<String> getCollectionList() {
        return aBiCollectionManager.getCollectionList();
    }

    @Override
    @ApiOperation(value = "gets column information about a collection.")
    public CollectionInfo getCollectionInfo(@QueryParam("collectionName") String collectionName) {
        return aBiCollectionManager.getCollectionInfo(collectionName);
    }

    @Override
    @ApiOperation(value = "gets record count for a collection.")
    public Long getRecordCountForCollection(@QueryParam("collectionName") String collectionName) {
        return aBiCollectionManager.getRecordCountForCollection(collectionName);
    }

    @Override
    @ApiOperation(value = "gets a data buffer for a specified collection.")
    public String getCollectionData(@QueryParam("collectionName") String collectionName,
                                    String collectionQueryObject) {
        return aBiCollectionManager.getCollectionData(collectionName, collectionQueryObject);
    }

    @Override
    @ApiOperation(value = "Download a file containing all of the collection data")
    public byte[] getDownloadCollectionData(@QueryParam("collectionName") String collectionName) {
        return aBiCollectionManager.getDownloadCollectionData(collectionName);
    }

    @Override
    @ApiOperation(value = "Delete a record from a collection")
    public Long deleteCollectionRecord(@QueryParam("collectionName") String collectionName, @QueryParam("recordId") String recordId) {
        return aBiCollectionManager.deleteCollectionRecord(collectionName, recordId);
    }

    @Override
    @ApiOperation(value = "performs validation on record prior to upsert")
    public CollectionValidationResult validateBeforeUpsert(@QueryParam("collectionName") String collectionName, String recordToUpdateJson) {
        return aBiCollectionManager.validateBeforeUpsert(collectionName, recordToUpdateJson);
    }

    @Override
    @ApiOperation(value = "updates a record in a collection from the specified JSON string on the body.")
    public Long upsertCollectionRecord(@QueryParam("collectionName") String collectionName, String recordToUpdateJson) {
        return aBiCollectionManager.upsertCollectionRecord(collectionName, recordToUpdateJson);
    }

}
