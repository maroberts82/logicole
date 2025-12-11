package logicole.gateway.services.realproperty;

import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class RpimInstallationProcessor  {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AuthoritativeDataService c;
    @Inject
    private SyncUtil syncUtil;
    @Inject
    private ILogger logger;



}
