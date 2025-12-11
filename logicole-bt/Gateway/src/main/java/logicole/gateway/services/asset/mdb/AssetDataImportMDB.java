package logicole.gateway.services.asset.mdb;

import logicole.common.datamodels.DataUploadObject;
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.NotificationProfile;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.FileProcessorMDB;
import logicole.gateway.services.asset.AssetDataImportService;
import logicole.gateway.services.system.NotificationService;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.TextMessage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@MessageDriven(name = "AssetDataImportMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/queue/AssetDataImport_Request"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "NonDurable"),
        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "AssetDataImport_Request"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "AssetDataImport_Request"),})
public class AssetDataImportMDB extends FileProcessorMDB {

    @Inject
    private AssetDataImportService assetDataImportService;
    @Inject
    private NotificationService notificationService;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    protected void processMessage(Message message) {

        DataUploadObject dataUploadObject = getTextData(message);
        String authoritativeSourceCode = dataUploadObject.fileType;
        logger.info(String.format("Processing authoritativeSourceCode: %s", authoritativeSourceCode));
        List<ApplicationNotification> notifications = new ArrayList<>();
        try {
            notifications = assetDataImportService.processAuthoritativeMaintenanceProcedures(authoritativeSourceCode, dataUploadObject);
        } catch (IOException | NoSuchFieldException | IllegalAccessException | ApplicationException e) {
            logger.error(e.getMessage(), e);
        }

        if (!notifications.isEmpty()) {
            List<NotificationProfile> notificationProfiles = new ArrayList<>();
            notificationProfiles.add(
                    new NotificationProfile(dataUploadObject.submitter.getId())
            );

            for (ApplicationNotification notification : notifications) {
                notification.subSystem = ENotificationType.ASSET_STAGING_LOAD_ERROR.subsystem;
                notification.profiles = notificationProfiles;
            }
            notificationService.createNotifications(notifications);
        }
    }

    public DataUploadObject getTextData(Message message) {
        TextMessage textMessage = (TextMessage) message;
        String dataLine = null;
        DataUploadObject uploadObject = null;

        try {
            dataLine = textMessage.getText();

            uploadObject = jsonUtil.deserialize(dataLine, DataUploadObject.class);
        } catch (JMSException | IOException e) {
            logger.info(e.getMessage(), e);
        }
        return uploadObject;
    }

}
