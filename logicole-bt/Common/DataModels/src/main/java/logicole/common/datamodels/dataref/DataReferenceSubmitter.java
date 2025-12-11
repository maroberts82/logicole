package logicole.common.datamodels.dataref;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.constants.JmsConstants;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class DataReferenceSubmitter {

    @Inject
    private JmsClient jmsClient;

    @Inject
    private ILogger logger;

    @Inject
    JSONUtil jsonUtil;

    private void submitUpdate(DataReferenceUpdate dataReferenceUpdate, String dataReferenceName) {
        try {
            Map<String, String> properties = new HashMap<>();
            properties.put(JmsConstants.JMS_TYPE_KEY, JmsConstants.JMS_TYPE_DATA_REF_UPDATE);
            properties.put(JmsConstants.UPDATE_TYPE_KEY, dataReferenceName);
            jmsClient.sendObjectMessageToTopic(dataReferenceUpdate, JmsConstants.DATA_REFERENCE_TOPIC, null, properties);
        } catch (Exception e) {
            // TODO Need to decide if failing to call a data reference update warrants failing the calling business application.
            // Currently, we are NOT failing the business application
            String errorMessage = String.format("DataReferenceSubmitter - Failure submittting Update for object %s on %s", dataReferenceUpdate.getRefObjectName(), dataReferenceName);
            logger.error(errorMessage, e);
        }
    }

    public <T extends PersistedEntity> void sendRefUpdate(String className, T obj, int previousHash) {
        Boolean isDeleted = obj.get_isDeleted();
        ReferenceObject ref = ((IReferencedData) obj).getRef();

        if ((ref != null && previousHash != ref.hashCode()) || ((ref != null) && Boolean.TRUE.equals(isDeleted))) {

            logger.debug("DataReferenceSubmitter - Starting submitUpdate for {} with id {}", className, ref.id);

            try {
                String refJson = jsonUtil.serialize(ref);
                DataReferenceUpdate update = new DataReferenceUpdate(className, refJson, isDeleted);

                submitUpdate(update, className);
            } catch (IOException e) {
                String msg = String.format("Could not serialize %s", obj.getClass());
                logger.warn(msg);
            }
            logger.debug("DataReferenceSubmitter - Completed submitUpdate for {} with id {}", className, ref.id);
        }

    }
}
