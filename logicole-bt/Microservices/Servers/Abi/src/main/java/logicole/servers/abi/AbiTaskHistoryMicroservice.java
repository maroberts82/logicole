package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiTaskHistoryMicroserviceApi;
import logicole.common.datamodels.abi.AbiTaskHistory;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AbiTaskHistoryMicroservice extends Microservice implements IAbiTaskHistoryMicroserviceApi {
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;

    public AbiTaskHistoryMicroservice() {
        super("ABi Task History");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiTaskHistoryManager;
    }

    @Override
    @ApiOperation(value = "Gets logging events by Category.")
    public List<AbiTaskHistory> getTaskHistoryByCategory(String category) {
        return abiTaskHistoryManager.getTaskHistoryByCategory(category);
    }

    @Override
    @ApiOperation(value = "Gets the count of task history records by requestId.")
    public long getTaskHistoryByRequestIdRecordCount(@QueryParam("requestId") String requestId) {
        return abiTaskHistoryManager.getTaskHistoryByRequestIdRecordCount(requestId);
    }

    @Override
    @ApiOperation(value = "Gets logging events by Request ID.")
    public List<AbiTaskHistory> getTaskHistoryByRequestId(@QueryParam("requestId") String requestId) {
        return abiTaskHistoryManager.getTaskHistoryByRequestId(requestId);
    }

    @Override
    @ApiOperation(value = "Download a task history file.")
    public byte[] getTaskHistoryFileBytes(@QueryParam("requestId") String requestId) throws IOException, ApplicationException {
        return abiTaskHistoryManager.getTaskHistoryFileBytes(requestId);
    }

    }
