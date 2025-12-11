package logicole.servers.communications.business;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.CommunicationsSequenceDao;
import logicole.servers.communications.dao.ImageDataCommunicationsDao;
import logicole.servers.communications.dao.ProcessCodeCommunicationsDao;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class CommunicationsAdminManager extends BaseManager {
    @Inject
    private DateUtil dateUtil;
    @Inject
    private ProcessCodeCommunicationsDao processCodeCommunicationsDao;
    @Inject
    private ImageDataCommunicationsDao imageDataCommunicationsDao;
    @Inject
    private CommunicationsSequenceDao communicationsSequenceDao;
    @Inject
    private ObjectMapper objectMapper;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao = communicationsSequenceDao;
    }

    public List<ProcessCode> getProcessCodeList() {
        return processCodeCommunicationsDao.getProcessCodeList();
    }

    public List<ProcessCode> getProcessCodeListByProcessCode(String code) {
        return processCodeCommunicationsDao.getProcessCodeListByProcessCode(code);
    }

    public ProcessCode getProcessCodeByProcessCode(String code) {
        return processCodeCommunicationsDao.getProcessCodeByProcessCode(code);
    }

    public ProcessCode getProcessCodeById(String id) {
        return processCodeCommunicationsDao.getProcessCodeById(id);
    }

    public ImageData getImageDataById(String id) {
        return imageDataCommunicationsDao.getImageDataById(id);
    }

    public ImageData getImageDataByResponseUuid(String responseUuid) {
        return imageDataCommunicationsDao.getImageDataByResponseUuid(responseUuid);
    }

    public ImageData saveImageData(ImageData imageData) {
        if (imageData != null) {
            if (StringUtil.isEmptyOrNull(imageData.getId())) {
                imageData = imageDataCommunicationsDao.insert(imageData);
            } else
                imageData = imageDataCommunicationsDao.update(imageData);
        }

        return imageData;
    }

    public List<ImageData> getImageDataList(Date startDate,
                                            Date endDate,
                                            String type,
                                            String subType,
                                            List<String> nodes) {
        return imageDataCommunicationsDao.getImageDataList(startDate, endDate, type, subType, nodes);
    }
}
