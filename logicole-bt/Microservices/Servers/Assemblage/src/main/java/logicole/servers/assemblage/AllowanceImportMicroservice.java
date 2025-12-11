package logicole.servers.assemblage;

import logicole.apis.assemblage.IAllowanceImportMicroserviceApi;
import logicole.common.datamodels.assemblage.AllowanceImport;
import logicole.common.datamodels.assemblage.AllowanceItemImport;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.notification.NotificationProfileUtil;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.servers.Microservice;
import logicole.servers.assemblage.business.AllowanceImportManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class AllowanceImportMicroservice extends Microservice implements IAllowanceImportMicroserviceApi {

    private static final String FROM = "LogiCole-AutomatedEmail@DoNotReply";

    @Inject
    private AllowanceImportManager allowanceImportManager;

    @Inject
    private FileUtil fileUtil;

    @Inject
    private NotificationProfileUtil notificationProfileUtil;

    public AllowanceImportMicroservice() {
        super("AllowanceImport");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = allowanceImportManager;
    }

    @Override
    public int getMaxFileSize() {
        return allowanceImportManager.getMaxFileSize();
    }

    @Override
    public boolean fileNameExists(String fileName) {
        return allowanceImportManager.fileNameExists(fileName);
    }

    @Override
    public List<AllowanceImport> getAllowanceImports() {
        return allowanceImportManager.getAllowanceImports();
    }

    @Override
    public void deleteAllowanceImportById(String allowanceImportId) {
        allowanceImportManager.deleteAllowanceImportById(allowanceImportId);
    }

    @Override
    public void deleteAllowanceItemImportById(String allowanceItemImportId) {
        allowanceImportManager.deleteAllowanceItemImportById(allowanceItemImportId);
    }

    @Override
    public List<AllowanceItemImport> getRelatedAllowanceItemImports(String allowanceImportId) {
        return allowanceImportManager.getRelatedAllowanceItemImports(allowanceImportId);
    }

    @Override
    public AssemblageItem insertAssemblageItem(AssemblageItem assemblageItem) {
        return allowanceImportManager.insertAssemblageItem(assemblageItem);
    }

    @Override
    public AssemblageItem updateAssemblageItem(AssemblageItem assemblageItem) {
        return allowanceImportManager.updateAssemblageItem(assemblageItem);
    }

    @Override
    public void deleteAssemblageItem(AssemblageItem assemblageItem) {
        allowanceImportManager.deleteAssemblageItem(assemblageItem);
    }

    @Override
    public AllowanceImport insertAllowanceImport(AllowanceImport allowanceImport) {

        return allowanceImportManager.insertAllowanceImport(allowanceImport);
    }

    @Override
    public AllowanceImport updateAllowanceImport(AllowanceImport allowanceImport) {
        return allowanceImportManager.updateAllowanceImport(allowanceImport);
    }

    @Override
    public AllowanceItemImport insertAllowanceItemImport(AllowanceItemImport allowanceItemImport) {
        return allowanceImportManager.insertAllowanceItemImport(allowanceItemImport);
    }

    @Override
    public AllowanceItemImport updateAllowanceItemImport(AllowanceItemImport allowanceItemImport) {
        return allowanceImportManager.updateAllowanceItemImport(allowanceItemImport);
    }

    @Override
    public void updateAllowanceItemImports(List<AllowanceItemImport> allowanceItemImports) {
        allowanceImportManager.updateAllowanceItemImports(allowanceItemImports);
    }

    @Override
    public void deleteAllowanceItemImport(AllowanceItemImport allowanceItemImport) {
        allowanceImportManager.deleteAllowanceItemImport(allowanceItemImport);
    }

    @Override
    public List<AssemblageItem> getItemsByAssemblageId(String assemblageId) {
        return allowanceImportManager.getItemsByAssemblageId(assemblageId);
    }

    @Override
    public ApplicationNotificationWrapper getAllowanceImportNotifications(ApplicationNotificationWrapper wrapper) {

        try {
            EmailMessage emailMessage = new EmailMessage();
            String emailBodyString = fileUtil.getClasspathFileString(wrapper.notificationType.fileName);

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

        } catch (IOException e) {
            logger.info("Failed to get Assemblage Allowance Import Notifications: " + e.getMessage(), e);
        }

        return wrapper;
    }
}
