package logicole.servers.asset;

import logicole.apis.asset.IAssetDataImportMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.notification.NotificationProfileUtil;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetDataImportManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Map;

@ApplicationScoped
public class AssetDataImportMicroservice extends Microservice implements IAssetDataImportMicroserviceApi {

    private static final String FROM = "LogiCole-AutomatedEmail@DoNotReply";
    @Inject
    private AssetDataImportManager assetDataImportManager;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private NotificationProfileUtil notificationProfileUtil;

    public AssetDataImportMicroservice() {
        super("Asset Data Import");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = assetDataImportManager;
    }


    @Override
    public ApplicationNotificationWrapper getAssetNotifications(ApplicationNotificationWrapper wrapper) throws IOException {

        EmailMessage emailMessage = new EmailMessage();
        String emailBodyString = "";

        emailBodyString = fileUtil.getClasspathFileString(wrapper.notificationType.fileName);

        if (emailBodyString != null) {
            for (Map.Entry<String, String> entry : wrapper.messageData.entrySet()) {
                emailBodyString = emailBodyString.replaceAll(entry.getKey(), entry.getValue());
            }
        }

        emailMessage.to.add(wrapper.submitterProfile.email);
        emailMessage.bcc.addAll(wrapper.emailAddresses);
        emailMessage.from = FROM;
        emailMessage.subject = wrapper.notificationType.subject;

        emailMessage.body = emailBodyString;
        wrapper.emailMessage = emailMessage;

        String notificationText = wrapper.notificationType.notificationText;
        for (Map.Entry<String, String> entry : wrapper.messageData.entrySet()) {
            notificationText = notificationText.replaceAll(entry.getKey(), entry.getValue());
        }

        ApplicationNotification applicationNotification = new ApplicationNotification();
        applicationNotification.content = notificationText;
        applicationNotification.profiles = notificationProfileUtil.buildProfiles(wrapper.applicationNotificationIds);
        applicationNotification.subSystem = wrapper.notificationType.subsystem;

        wrapper.notification = applicationNotification;

        return wrapper;
    }

}
