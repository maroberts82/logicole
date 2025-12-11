package logicole.common.general.threading;

import javax.annotation.Resource;
import javax.enterprise.concurrent.ManagedExecutorService;
import javax.enterprise.concurrent.ManagedScheduledExecutorService;
import javax.enterprise.context.ApplicationScoped;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

@ApplicationScoped
public class LogiColeExecutorService {

    @Resource
    private ManagedExecutorService executorService;

    @Resource
    private ManagedScheduledExecutorService scheduledExecutorService;

    public ExecutorService getExecutorService(){
        return executorService;
    }

    public ScheduledExecutorService getScheduledExecutorService(){
        return scheduledExecutorService;
    }
}
