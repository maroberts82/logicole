package logicole.common.general.jms;

import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;

import java.io.Serializable;
import java.util.Map;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.Destroyed;
import javax.inject.Inject;
import javax.jms.*;

@ApplicationScoped
public class JmsClient {
    @Resource(lookup = "java:jboss/DefaultJMSConnectionFactory")
    ConnectionFactory jmsConnectionFactory;

    private JMSContext jmsContext;

    @Inject
    private ILogger logger;

    public static final String BUSINESS_EVENT = "BusinessEvent";


    @PostConstruct
    private void postConstruct() {
        jmsContext = jmsConnectionFactory.createContext();
    }

    @PreDestroy
    private void preDestroy() {
        jmsContext.close();
    }

    public synchronized void sendTextMessageToQueue(String request, String destination, String jmsType, Map<String, String> properties) {
        Queue queue = getQueue(destination);
        TextMessage textMessage = createTextMessage(request, jmsType, properties);
        send(queue, textMessage);
    }

    public synchronized void sendObjectMessageToTopic(Serializable requestObject, String destination, String jmsType, Map<String, String> properties) {
        Topic topic = getTopic(destination);
        ObjectMessage objectMessage = createObjectMessage(requestObject, jmsType,properties);
        send(topic, objectMessage);
    }

    private TextMessage createTextMessage(String text, String jmsType, Map<String, String> properties) {
        TextMessage textMessage = jmsContext.createTextMessage(text);
        if (jmsType != null) setJmsTypeOnMessage(textMessage, jmsType);
        if (properties != null) setMessageProperties(textMessage, properties);
        return textMessage;
    }

    private ObjectMessage createObjectMessage(Serializable serializable, String jmsType, Map<String, String> properties) {
        ObjectMessage objectMessage = jmsContext.createObjectMessage(serializable);
        if (jmsType != null) setJmsTypeOnMessage(objectMessage, jmsType);
        if (properties != null) setMessageProperties(objectMessage, properties);
        return objectMessage;
    }

    private Queue getQueue(String queueName) {
        return jmsContext.createQueue(queueName);
    }

    private Topic getTopic(String topicName) {
        return jmsContext.createTopic(topicName);
    }

    private JMSProducer getProducer() {
        return jmsContext.createProducer();
    }

    private void setJmsTypeOnMessage(Message message, String jmsType) {
        try {
            message.setJMSType(jmsType);
        } catch (JMSException jmsException) {
            String errorMessage = String.format("Could not set jmsType of %s on message %s", jmsType, message.toString());
            throw new RuntimeException(errorMessage, jmsException);
        }
    }

    private void setMessageProperties(Message message, Map<String, String> properties) {
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            try {
                message.setStringProperty(entry.getKey(), entry.getValue());
            } catch (JMSException jmsException) {
                String errorMessage = String.format("Could not set property %s with value %s on %s on message %s", entry.getKey(), entry.getValue(), message.toString());
                throw new RuntimeException(errorMessage, jmsException);
            }
        }
    }

    private void send(Destination destination, Message message) {
        String jmsType = "unknown";
        String jmsMessageId = "unknown";

        JMSProducer producer = getProducer();
        try {
            jmsType = message.getJMSType();
            jmsMessageId = message.getJMSMessageID();
        } catch (JMSException jmsException) {
            logger.warn("Error getting jmsType or jmsMessageId from message. Message: {}", message);
        }

        logger.debug("Sending JMS Message to {}.  Message: Id: {}, JMS Type: {}", destination, jmsMessageId, jmsType);

        producer.send(destination, message);

        logger.debug("Sent    JMS Message to {}.  Message: Id: {}, JMS Type: {}", destination, jmsMessageId, jmsType);
    }
}