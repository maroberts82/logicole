package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiStagingJoinMicroserviceApi;
import logicole.common.datamodels.abi.staging.ABiManagerBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.MmcProductIdentifierMapRecord;
import logicole.common.datamodels.abi.staging.join.InitiateJoinSettings;
import logicole.common.datamodels.abi.staging.join.JoinRecordCommand;
import logicole.common.datamodels.abi.staging.join.JoinStagingRecordsState;
import logicole.common.datamodels.abi.staging.join.StagingRecordByMmc;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.staging.AbiStagingJoinManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class AbiStagingJoinMicroservice extends Microservice implements IAbiStagingJoinMicroserviceApi {

    @Inject
    private AbiStagingJoinManager abiStagingJoinManager;

    public AbiStagingJoinMicroservice() {
        super("ABi Staging Join");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiStagingJoinManager;
    }

    @Override
    @ApiOperation(value = "initiate the join record process by providing a list of candidate record ids and the preferred record id.")
    public JoinStagingRecordsState initiateJoinRecordProcess(InitiateJoinSettings settings) {
        return abiStagingJoinManager.initiateJoinRecordProcess(settings);
    }

    @Override
    @ApiOperation(value = "obtains the master record.")
    public AbiCatalogStaging getMasterRecord(JoinRecordCommand joinRecordCommand) {
        return abiStagingJoinManager.getMasterRecord(joinRecordCommand);
    }

    @Override
    @ApiOperation(value = "saves the join record.")
    public AbiCatalogStaging processSaveJoinRecordCommand(ABiManagerBuilder aBiManagerBuilder) {
        return abiStagingJoinManager.processSaveJoinRecordCommand(aBiManagerBuilder);
    }

    @Override
    @ApiOperation(value = "searched to see if old MmcProductIdentifier exist.")
    public boolean doesOldMmcProductIdentifierExist(Integer childMmcId) {
        return abiStagingJoinManager.doesOldMmcProductIdentifierExist(childMmcId);
    }

    @Override
    @ApiOperation(value = "inserts a new Mmc Product")
    public void insertNewMmcProductList(List<MmcProductIdentifierMapRecord> recordList) {
        abiStagingJoinManager.insertNewMmcProductList(recordList);
    }

    @Override
    @ApiOperation(value = "saves the master record")
    public AbiCatalogStaging saveMasterRecord(ABiManagerBuilder aBiManagerBuilder) {
        return abiStagingJoinManager.saveMasterRecord(aBiManagerBuilder);
    }

    @Override
    @ApiOperation(value = "sets the merge to field")
    public Integer setMergedToField(@QueryParam("childId") String childId, @QueryParam("mergedToId") String mergedToId) {
        return abiStagingJoinManager.setMergedToField(childId, mergedToId);
    }

    @Override
    @ApiOperation(value = "deletes record identified by masterRecordId if it has a catalogSource of 'MergeInitiated")
    public void deleteMergeInitiatedRecord(@QueryParam("masterRecordId") String masterRecordId) {
        abiStagingJoinManager.deleteMergeInitiatedRecord(masterRecordId);
    }

    @Override
    @ApiOperation(value = "Get a list of ABi Catalog Staging records that may be able to be merged since they share a common MMC Product Identifier.")
    public List<StagingRecordByMmc> getMergePossibilitiesByMmc() {
        return abiStagingJoinManager.getMergePossibilitiesByMmc();
    }

    @Override
    @ApiOperation(value = "returns a list of records that have been merged.")
    public List<AbiCatalogStaging> getMergedRecordList(@QueryParam("filterData") String filterData) {
        return abiStagingJoinManager.getMergedRecordList(filterData);
    }

    @Override
    @ApiOperation(value = "undoes a merge operation and returns a list of the children records that were previously joined.")
    public List<AbiCatalogStaging> undoMerge(@QueryParam("masterRecordId") String masterRecordId) {
        return abiStagingJoinManager.undoMerge(masterRecordId);
    }

    @Override
    @ApiOperation(value = "gets the join record state for specified masterRecordId")
    public JoinStagingRecordsState getJoinStagingRecordsState(@QueryParam("masterRecordId") String masterRecordId) {
        return abiStagingJoinManager.getJoinStagingRecordsState(masterRecordId);
    }

}
