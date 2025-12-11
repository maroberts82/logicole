package logicole.common.general.logging;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Default;
import javax.enterprise.inject.Produces;
import javax.enterprise.inject.spi.InjectionPoint;

@ApplicationScoped
public class LogManager {

    private static final String HISTORY = "appHistoryLogger";
    private static final String DEVELOPER = "developerLogger";
    public static final ILogger developerLogger = new LoggerImpl(DEVELOPER);

//    @Inject
//    private MessageProducerImpl messageProducer;
//    @Inject
//    private JmsClient jmsClient;

    @Produces
    @BusinessTierLog
    ILogger getBusinessTierLogger(InjectionPoint ip) {
//       return new LoggerImpl(DEVELOPER);
       //return new KafkaILogger(HISTORY, messageProducer, new LoggerImpl(HISTORY));
        return new LoggerImpl(HISTORY);
        //return new QueueLogger(HISTORY, jmsClient, new LoggerImpl(HISTORY));
    }

    @Produces
    @Default
    ILogger getDevelopmentLogger(InjectionPoint ip) {
        return new LoggerImpl(DEVELOPER);
    }

}
