package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiStagingMoveRecordsMicroserviceApi;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.MoveRecordsResponse;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.staging.AbiStagingMoveRecordsManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AbiStagingMoveRecordsMicroservice extends Microservice implements IAbiStagingMoveRecordsMicroserviceApi {
    @Inject
    private AbiStagingMoveRecordsManager abiStagingMoveRecordsManager;

    public AbiStagingMoveRecordsMicroservice() {
        super("ABi Staging Move Records");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiStagingMoveRecordsManager;
    }

    @Override
    @ApiOperation(value = "published the given ABi Catalog Record to Production table")
    public ABiCatalogRecordUpdate publishRecordToProduction(AbiCatalogStaging abiCatalogStaging) {
        return abiStagingMoveRecordsManager.publishRecordToProduction(abiCatalogStaging);
    }

    @Override
    @ApiOperation(value = "Moves all ABi Staging records with a recordStatus of 'Approved' to the ABi Production database. " +
            "Records that are successfully moved will be updated to have a recordStatus of 'Published")
    public MoveRecordsResponse moveApprovedStagingRecordsToProduction() {
        return abiStagingMoveRecordsManager.moveApprovedStagingRecordsToProduction();
    }

    }
