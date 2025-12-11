package logicole.servers.communications;

import logicole.apis.communications.ICommunicationsAdminMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.datamodels.communications.commssequence.CommunicationsSequence;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsAdminManager;
import logicole.servers.communications.business.SequenceManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class CommunicationsAdminMicroservice extends Microservice implements ICommunicationsAdminMicroserviceApi {

    @Inject
    private CommunicationsAdminManager communicationsAdminManager;
    @Inject
    private SequenceManager sequenceManager;

    public CommunicationsAdminMicroservice() {
        super("Communications Admin");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = communicationsAdminManager;
    }

    public List<ProcessCode> getProcessCodeList() {
        return communicationsAdminManager.getProcessCodeList();
    }

    public List<ProcessCode> getProcessCodeListByProcessCode(String code) {
        return communicationsAdminManager.getProcessCodeListByProcessCode(code);
    }

    public ProcessCode getProcessCodeByProcessCode(String code) {
        return communicationsAdminManager.getProcessCodeByProcessCode(code);
    }

    @Override
    public ProcessCode getProcessCodeById(String id) {
        return communicationsAdminManager.getProcessCodeById(id);
    }

    public ImageData getImageDataById(String id) {
        return communicationsAdminManager.getImageDataById(id);
    }

    public ImageData getImageDataByResponseUuid(String responseUuid) {
        return communicationsAdminManager.getImageDataByResponseUuid(responseUuid);
    }

    public ImageData saveImageData(ImageData imageData) {
        return communicationsAdminManager.saveImageData(imageData);
    }

    public CommunicationsSequence getNextSequenceForOrgId(String orgIdentifier, String sequencePrefix) {
        return sequenceManager.getNextSequenceForOrgId(orgIdentifier, sequencePrefix);
    }

    public CommunicationsSequence getNextUniqueIdForOrgId(String orgIdentifier) {
        return sequenceManager.getNextUniqueIdForOrgId(orgIdentifier);
    }

    public CommunicationsSequence getNextCallNumberForOrgId(String orgIdentifier) {
        return sequenceManager.getNextCallNumberForOrgId(orgIdentifier);
    }

    public List<ImageData> getImageDataList(Date startDate,
                                            Date endDate,
                                            String type,
                                            String subtype,
                                            List<String> nodes) {
        return communicationsAdminManager.getImageDataList(startDate, endDate, type, subtype, nodes);
    }
}
