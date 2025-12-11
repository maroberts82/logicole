package logicole.common.general.util;

import logicole.common.general.logging.ILogger;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.net.InetAddress;
import java.net.UnknownHostException;

@ApplicationScoped
public class SystemUtil {
    @Inject
    ILogger logger;

    public String getEnv(String name) {
        return System.getenv("JBOSS_HOME");
    }

    public String getLocalMachineName() {
        String localMachineName = null;
        try {
            InetAddress localMachine = InetAddress.getLocalHost();
            localMachineName = localMachine.getHostName();
        } catch (UnknownHostException e) {
            logger.warn("SystemUtil.getLocalMachineName: Server name unavailable");
        }
        return localMachineName;
    }

    public boolean sleep(long milliseconds){
        boolean wasInterrupted = false;
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            wasInterrupted = true;
        }

        return wasInterrupted;
    }


}
