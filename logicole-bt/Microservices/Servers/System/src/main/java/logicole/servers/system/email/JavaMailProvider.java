package logicole.servers.system.email;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.system.business.SystemConfigurationManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.*;
import javax.mail.internet.*;
import javax.mail.util.ByteArrayDataSource;


@ApplicationScoped
public class JavaMailProvider {

    private DataSource lcSealImgSource = null;
    private static final String CONTENT_TYPE = "text/html";
    private static final String UNABLE_TO_SEND = "Unable to send email.";

    @Inject
    private ILogger logger;
    @Inject
    private SystemConfigurationManager systemConfigurationManager;
    @Inject
    private EmailTransportFacade transport;
    @Inject
    private InternetAddressUtil internetAddressUtil;

    private InternetAddress fromEmailAddress = null;

    @PostConstruct
    public void init() {
        setAdminEmail();
        setLcSealImgSource();
    }

    private void addRecipients(Message msg, Message.RecipientType type, InternetAddress[] recipients) throws MessagingException {
        if (recipients != null && recipients.length > 0) {
            msg.setRecipients(type, recipients);
        }
    }

    private DataSource getLcSealImgSource() {
        if(null == lcSealImgSource){
            setLcSealImgSource();
        }
        return lcSealImgSource;
    }

    private void setAdminEmail(){
        String adminEmail = systemConfigurationManager.getAdminEmailAddress();
        try {
            fromEmailAddress = internetAddressUtil.toInternetAddress(adminEmail);
        } catch (AddressException e) {
            logger.error("A valid 'from' email address could not be established for the LogiCole system");
        }
    }

    private void setLcSealImgSource(){

        try (InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("LogiColeSeal100x100.jpg")) {

            lcSealImgSource = new ByteArrayDataSource(inputStream, CONTENT_TYPE);
        } catch (IOException e) {
            logger.error("Unable to load LC Seal for emails: " + e.getMessage());
        }
    }

    boolean areValidEmailParams(String subject, String body, InternetAddress[] to, InternetAddress from){
        boolean isOk = true;
        if(StringUtil.isBlankOrNull(subject) || StringUtil.isBlankOrNull(body) || null == to || null == from) {
            isOk = false;
        }
        return isOk;
    }

    public void sendMessageWithBuilder(EmailMessageBuilder builder) throws ApplicationException {

        if (fromEmailAddress == null){
            logger.error("A valid 'from' email address has not been established for the LogiCole system. Email NOT sent.");
            throw new ApplicationException(UNABLE_TO_SEND);
        }

        try {
            EmailMessage message = builder.build();
            sendMail(
                    message.subject,
                    message.body,
                    fromEmailAddress,
                    internetAddressUtil.toInternetAddress(message.to),
                    internetAddressUtil.toInternetAddress(message.cc),
                    internetAddressUtil.toInternetAddress(message.bcc)
            );
        }  catch (MessagingException | ValidationException e) {
            logger.error(e.getMessage());
            throw new ApplicationException(UNABLE_TO_SEND);
        }

    }

    public void sendMail(String subject, String body, InternetAddress from, InternetAddress[] to,
                         InternetAddress[] cc, InternetAddress[] bcc)
            throws MessagingException {

        String host = systemConfigurationManager.getEmailHost();
        String port = systemConfigurationManager.getEmailPort();
        String protocol = systemConfigurationManager.getEmailProtocol();

        if (host == null || "".equals(host)) {
            logger.warn("Email SMTP server configuration is required in order to send emails. Mail not sent");
        } else {
            final Properties properties = new Properties();
            properties.put("mail.transport.protocol", protocol);
            properties.put("mail.smtp.host", host);
            properties.put("mail.smtp.port", port);
            final Message emailMessage = new MimeMessage(Session.getDefaultInstance(properties));

            emailMessage.addHeader("Content-type", "text/HTML; charset=UTF-8");
            emailMessage.addHeader("format", "flowed");
            emailMessage.addHeader("Content-Transfer-Encoding", "8bit");

            emailMessage.setFrom(from);

            addRecipients(emailMessage, Message.RecipientType.TO, to);
            addRecipients(emailMessage, Message.RecipientType.CC, cc);

            if(null != bcc){
                addRecipients(emailMessage, Message.RecipientType.BCC, bcc);
            }

            emailMessage.setSubject(subject);

            // Create the message body part
            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setContent(body, CONTENT_TYPE);

            // Create a multipart message for attachment
            Multipart multipart = new MimeMultipart();

            // Set text message part
            multipart.addBodyPart(messageBodyPart);

            // Create message part for attached image
            messageBodyPart = new MimeBodyPart();

            // Valid file location
            DataSource imgSource = getLcSealImgSource();
            messageBodyPart.setDataHandler(new DataHandler(imgSource));
            messageBodyPart.setFileName("LogiColeSeal.jpg");

            // Trick is to add the content-id header here, this tells the html message to use the attached image by its content id
            messageBodyPart.setHeader("Content-ID", "image_id");

            // Set attached image part
            multipart.addBodyPart(messageBodyPart);

            // Add it all
            emailMessage.setContent(multipart);

            // Send it!
            transport.send(emailMessage);
        }
    }

}
