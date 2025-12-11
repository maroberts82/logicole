package logicole.common.servers.servers;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.HealthCheckResult.EHealthStatus;
import logicole.common.datamodels.VersionInformation;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.InitializationRoutineRef;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.history.BusinessMethodExecutioner;
import logicole.common.servers.history.MessageFactory;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.Initialized;
import javax.enterprise.event.Observes;
import javax.inject.Inject;
import javax.interceptor.AroundInvoke;
import javax.interceptor.InvocationContext;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

public abstract class Microservice<T extends BaseManager> implements IMicroserviceApi {

    static final String IMPLEMENTATION_VERSION = "Implementation-Version";
    static final String LOGICOLE_VERSION = "LogiCole-Version";
    static final String BUILD_TIME = "Build-Time";
    static final String API_TYPE = "Microservice";

    public static final String SPECIFICATION_TITLE = "Specification-Title";

    private Microservice() {
        name = null;
    }

    public Microservice(String name) {
        this.name = name;
    }

    private final String name;

    protected T manager;


    @Context
    private HttpServletResponse response;

    @Inject
    private ServletContext servletContext;
    @Inject
    private RequestData requestData;
    @Inject
    private MessageFactory logMessageFactory;
    @Inject
    protected ILogger logger;
    @Inject
    private BusinessMethodExecutioner businessMethodExecutioner;

    protected void postConstruct(){
        // Only kept for now so that all the @Override statements in derived classes are not invalid.
    }

    private void onInitialize(@Observes @Initialized(ApplicationScoped.class) ServletContext payload) {
        try {
            logger.debug("initializing Base Microservice {} - Begun", name);
            onInitialized();
            logger.debug("initializing Base Microservice {} - Complete", name);
        } catch (Exception e) {
            // Fortify Note: Not sure of the risk of removing this catch. The code doesn't seem to throw anything so
            //               the catch isn't, technically, necessary.
            logger.error(String.format("initializing Base Microservice %s - Error", name), e);
        }
    }

    protected void onInitialized(){
        // to be overloaded in derived classes for specific initialization needs
    }


    @AroundInvoke
    public Object aroundInvoke(InvocationContext ctx) throws Exception{
        return businessMethodExecutioner.execute(BusinessMethodExecutioner.ETier.Microservice, ctx, null, response);
    }

    public String getName() {
        return name;
    }

    public HealthCheckResult checkHealth() {
        if (manager == null){
            logger.warn("CheckHealth: The manager instance in BaseGatewayService for " + this.getClass().getName() + " is null");
            return new HealthCheckResult(this.name, "gateway", EHealthStatus.Skipped, EHealthStatus.Skipped);
        }else {
            logger.debug("CheckHealth: The manager instance in BaseGatewayService for " + this.getClass().getName() + " is being called to get health");
            return manager.checkHealth();
        }
    }

    @Override
    public VersionInformation getVersionInformation() throws IOException {
        Manifest manifest = getManifest();
        Attributes attr = manifest.getMainAttributes();

        VersionInformation versionInformation = new VersionInformation();
        versionInformation.componentType = "Application";
        versionInformation.name = attr.getValue(SPECIFICATION_TITLE);
        versionInformation.implementationVersion = attr.getValue(IMPLEMENTATION_VERSION);
        versionInformation.logicoleVersion = attr.getValue(LOGICOLE_VERSION);
        String bDate = attr.getValue(BUILD_TIME);

        if(!StringUtil.isEmptyOrNull(bDate) && bDate.length() > 10){
            bDate = bDate.substring(0, 10);
        }
        versionInformation.buildDate = bDate;

        return versionInformation;
    }

    Manifest getManifest() throws IOException {
        Manifest manifest = null;
        try (InputStream inputStream = servletContext.getResourceAsStream("/META-INF/MANIFEST.MF")){
            manifest = new Manifest(inputStream);
        }
        return manifest;
    }

    @Override
    public InitializationRoutineResult executeInitializationRoutine(InitializationRoutineRef initializationRoutineRef) {
        return manager.executeInitializationRoutine(initializationRoutineRef);
    }

    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate){
        manager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    public List<BusinessEventHistory> searchBusinessEventHistory(String searchString) {
        return manager.searchBusinessEventHistory(searchString);
    }

    public List<BusinessEventHistory> findByReferenceObjectId(@QueryParam("id")  String id) {
        return manager.findByReferencObjectId(id);
    }

    public BusinessEventHistory getBusinessEventById(@QueryParam("id")  String id) {
        return manager.getBusinessEventById(id);
    }

    @Override
    public ESearchEngine getSearchEngine() {
        return manager.getSearchEngine();
    }

    @Override
    public SearchResult<BusinessEventHistory> getTransactionHistorySearchResults(SearchInput searchInput) {
        return manager.getTransactionHistorySearchResults(searchInput);
    }

}
