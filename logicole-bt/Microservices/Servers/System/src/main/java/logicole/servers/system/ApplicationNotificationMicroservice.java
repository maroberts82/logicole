package logicole.servers.system;

import logicole.apis.system.IApplicationNotificationMicroserviceApi;
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.ApplicationNotificationManager;
import logicole.servers.system.email.EmailManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class ApplicationNotificationMicroservice extends Microservice implements IApplicationNotificationMicroserviceApi {
    @Inject
    private EmailManager emailManager;

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private ApplicationNotificationManager applicationNotificationManager;

    public ApplicationNotificationMicroservice() {
        super("System Application Notification");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = emailManager;
    }

    @Override
    public ApplicationNotification addSystemNotification(ApplicationNotification applicationNotification) {
        return null;
    }

    @Override
    public void sendEmail(EmailMessage emailMessage) {
        String messageString = null;
        try {
            messageString = jsonUtil.serialize(emailMessage);
            emailManager.sendMessage(emailMessage);
            logger.info(messageString);
        } catch (MessagingException | IOException e) {
            logger.info("Email message failed to send - " + messageString, e);
        }
    }

    @Override
    public void sendEmailWithResponse(EmailMessage emailMessage) throws ApplicationException {
        String messageString = null;
        try {
            messageString = jsonUtil.serialize(emailMessage);
            emailManager.sendMessage(emailMessage);
            logger.info(messageString);
        } catch (Exception e) {
            throw new ApplicationException("Send Email Failed ", e);
        }
    }

    @Override
    public void createNotification(ApplicationNotification notification) {
        applicationNotificationManager.createNotification(notification);
    }

    @Override
    public List<ApplicationNotification> getUnreadNotifications() {
        return applicationNotificationManager.getUnreadNotifications();
    }

    @Override
    public List<ApplicationNotification> getAllNotifications() {
        return applicationNotificationManager.getAllNotifications();
    }

    @Override
    public void createNotifications(List<ApplicationNotification> notifications) {
        for (ApplicationNotification notification : notifications) {
            applicationNotificationManager.createNotification(notification);
        }
    }

    @Override
    public List<ApplicationNotification> markNotificationAsRead(String notificationId) {
        return applicationNotificationManager.markNotificationAsRead(notificationId);
    }

    @Override
    public Long getUnreadNotificationCount() {
        return applicationNotificationManager.getUnreadNotificationCount();
    }
}
