package logicole.common.crossservice.mdb;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.constants.JmsConstants;
import logicole.common.general.logging.ILogger;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.security.token.SystemUserTokenUtil;
import logicole.common.general.util.JSONUtil;

import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.ObjectMessage;
import javax.jms.TextMessage;
import java.io.IOException;

public abstract class BaseMDB implements MessageListener {

    @Inject
    protected CurrentUserBT currentUserBT;
    @Inject
    protected SystemUserTokenUtil systemUserTokenUtil;
    @Inject
    protected ILogger logger;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    public void onMessage(Message message) {
        try {
            try {
                logMessage(message, "received");
                setCurrentUserBT();
                processMessage(message);
                logMessage(message, "completed");
            } catch (Exception e) {
                logger.error(e);
                logMessage(message, "failed");
            }
        } catch (Exception ex) {
            // this catch block PURPOSEFULLY left empty to eliminate any possibility of an exception leaving this method
        }
    }

    private void logMessage(Message message, String eventType) {
        String messageType;
        String messageId;
        String updateType;

        try {
             messageType = message.getJMSType();
             messageId = message.getJMSMessageID();
             updateType = message.getStringProperty(JmsConstants.UPDATE_TYPE_KEY);

            logger.debug("JMS Message {}. \n\tMessageId: {} \n\tType: {}\n\tUpdate Type: {}", eventType, messageId, messageType, updateType);
        } catch (JMSException e) {
            logger.error("Could not log jms message in BaseMDB.logMessage", e);
        }
    }

    // Override in subclasses
    protected void processMessage(Message message) {
    }

    protected String determineJmsType(Message message) {

        String jmsType = null;
        try {
            jmsType = message.getJMSType();
        } catch (JMSException e) {
            jmsType = JmsConstants.JMS_TYPE_UNKNOWN;
        }
        if (jmsType == null) {
            jmsType = JmsConstants.JMS_TYPE_UNKNOWN;
        }
        return jmsType;
    }

    private void setCurrentUserBT() {

        CurrentUser mdbUser = generateMdbCurrentUser();
        String mdbUserJsonWebToken =
                systemUserTokenUtil.getJwtForSystemUserProfile(
                        SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);

        currentUserBT.setCurrentUser(mdbUser);
        currentUserBT.setJsonWebToken(mdbUserJsonWebToken);
        currentUserBT.setAlreadySecure(true);
    }

    private CurrentUser generateMdbCurrentUser() {

        CurrentUser mdbUser = new CurrentUser();
        mdbUser.profile = new UserProfile();
        mdbUser.profile.pkiDn = SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY;
        mdbUser.profile.firstName = SecurityConstants.MDB_SPECIAL_USER_PROFILE_FIRST_NAME;
        mdbUser.profile.lastName = SecurityConstants.MDB_SPECIAL_USER_PROFILE_LAST_NAME;
        return mdbUser;
    }

}
