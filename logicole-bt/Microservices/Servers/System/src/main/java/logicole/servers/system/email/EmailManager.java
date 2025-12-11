package logicole.servers.system.email;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.business.ConfigurationManagerFactory;
import logicole.servers.system.dao.ConfigurationDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;



@ApplicationScoped
public class EmailManager extends BaseManager {

    @Inject
    private JavaMailProvider mailProvider;
    @Inject
    private InternetAddressUtil internetAddressUtil;
    @Inject
    private ConfigurationManagerFactory systemConfigurationManagerFactory;
    @Inject
    private ILogger logger;
    @Inject
    private ConfigurationDao configurationDao;

    private InternetAddress fromEmailAddress = null;

    @PostConstruct
    void init(){
        baseMongoDao = configurationDao;
        String adminEmail = systemConfigurationManagerFactory.buildConfigurationManager().getAdminEmailAddress();
        try {
            fromEmailAddress = internetAddressUtil.toInternetAddress(adminEmail);
        } catch (AddressException e) {
            logger.warn("A valid 'from' email address could not be established for the LogiCole system");
        }
    }

    public void sendMessageWithBuilder(EmailMessageBuilder builder) throws MessagingException, ValidationException {
        EmailMessage msg = builder.build();
        sendMessage(msg);
    }

    public void sendMessage(EmailMessage message) throws MessagingException {

        if (fromEmailAddress == null){
            logger.warn("A valid 'from' email address has not been established for the LogiCole system. Email NOT sent.");
            return;
        }

        mailProvider.sendMail(
                message.subject,
                message.body,
                fromEmailAddress,
                internetAddressUtil.toInternetAddress(message.to),
                internetAddressUtil.toInternetAddress(message.cc),
                internetAddressUtil.toInternetAddress(message.bcc)
        );
    }

}
