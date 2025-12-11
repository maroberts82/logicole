package logicole.servers.assemblage;

import logicole.apis.assemblage.IAssemblageStagingMicroserviceApi;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.assemblage.MoveStageAuthoritativeAssemblageResponse;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.notification.NotificationProfileUtil;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.servers.Microservice;
import logicole.servers.assemblage.business.AuthoritativeAssemblageStagingManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class AssemblageStagingMicroservice extends Microservice implements IAssemblageStagingMicroserviceApi {
    @Inject
    private AuthoritativeAssemblageStagingManager authoritativeAssemblageStagingManager;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private NotificationProfileUtil notificationProfileUtil;

    private static final String FROM = "LogiCole-AutomatedEmail@DoNotReply";

    public AssemblageStagingMicroservice() {
        super("Assemblage Staging");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = authoritativeAssemblageStagingManager;
    }

    @Override
    public AuthoritativeAssemblage addAuthoritativeAssemblageToStage(AuthoritativeAssemblage authoritativeAssemblage) {
        return authoritativeAssemblageStagingManager.addAuthoritativeAssemblageToStage(authoritativeAssemblage);
    }

    @Override
    public AuthoritativeAssemblage updateAuthoritativeAssemblageToStage(AuthoritativeAssemblage authoritativeAssemblage) {
        return authoritativeAssemblageStagingManager.updateAuthoritativeAssemblageToStage(authoritativeAssemblage);
    }

    @Override
    public AuthoritativeAssemblage addRejectComments(AuthoritativeAssemblage authoritativeAssemblage) {
        return authoritativeAssemblageStagingManager.addRejectComments(authoritativeAssemblage);
    }

    @Override
    public AuthoritativeAssemblage removeRejectComments(AuthoritativeAssemblage authoritativeAssemblage) {
        return authoritativeAssemblageStagingManager.removeRejectComments(authoritativeAssemblage);
    }

    @Override
    public void deleteAuthoritativeAssemblageStagingItems(String authoritativeAssemblageId) {
        authoritativeAssemblageStagingManager.deleteAuthoritativeAssemblageStagingItems(authoritativeAssemblageId);
    }

    @Override
    public int addAuthoritativeAssemblageProductsToStage(List<AuthoritativeAssemblageProduct> items) {
        return authoritativeAssemblageStagingManager.addAuthoritativeAssemblageProductsToStage(items);
    }

    @Override
    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsInStageByIdIn(String id) {
        return authoritativeAssemblageStagingManager.getAuthoritativeAssemblageProductsInStageByIdIn(id);
    }

    @Override
    public ESearchEngine getAuthoritativeAssemblageStagingSearchEngine() {
        return authoritativeAssemblageStagingManager.getAuthoritativeAssemblageStagingSearchEngine();
    }

    @Override
    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageStagingSearchResults(SearchInput searchInput) {
        return authoritativeAssemblageStagingManager.getAuthoritativeAssemblageStagingSearchResults(searchInput);
    }

    @Override
    public MoveStageAuthoritativeAssemblageResponse moveApprovedStagingAuthoritativeAssemblagesToProduction() {
        return authoritativeAssemblageStagingManager.moveApprovedStagingAuthoritativeAssemblagesToProduction();
    }

    @Override
    public List<AuthoritativeAssemblage> getApprovedAuthoritativeAssemblagesInStage() {
        return authoritativeAssemblageStagingManager.getApprovedAuthoritativeAssemblagesInStage();
    }


        @Override
    public void publishAuthoritativeAssemblageToProduction(AuthoritativeAssemblage authoritativeAssemblage) {
        authoritativeAssemblageStagingManager.publishAuthoritativeAssemblageToProduction(authoritativeAssemblage);
    }

    @Override
    public void markOutOfDateInstances(AuthoritativeAssemblage authoritativeAssemblage) {
        authoritativeAssemblageStagingManager.markOutOfDateInstances(authoritativeAssemblage);
    }

    @Override
    public AuthoritativeAssemblage findStageAuthoritativeAssemblageById(String authoritativeAssemblageId) {
        return authoritativeAssemblageStagingManager.findStageAuthoritativeAssemblageById(authoritativeAssemblageId);
    }

    @Override
    public ApplicationNotificationWrapper getAssemblageStagingNotifications(ApplicationNotificationWrapper wrapper) {
        try {
            EmailMessage emailMessage = new EmailMessage();
            String emailBodyString;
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

        } catch (IOException e) {
            logger.info("Failed to get Assemblage Staging Notifications: " + e.getMessage(), e);
        }

        return wrapper;
    }

    @Override
    public String getAssemblageConfigurationValue(String configurationPropertyName) {
        return authoritativeAssemblageStagingManager.getConfigValue(configurationPropertyName);
    }
}
