package logicole.servers.inventory;

import logicole.apis.inventory.IExcessMicroserviceApi;
import logicole.common.datamodels.inventory.Excess;
import logicole.common.datamodels.inventory.PotentialExcess;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.ExcessManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ExcessMicroservice extends Microservice<ExcessManager> implements IExcessMicroserviceApi {

    @Inject
    private ExcessManager excessManager;


    public ExcessMicroservice() {
        super("Excess");
    }

    @Override
    protected void postConstruct() {
        this.manager = excessManager;

    }

    @Override
    public Excess getExcessDetailById(String excessId) {
        return excessManager.getExcessDetailById(excessId);
    }

    @Override
    public List<Excess> getExcessReportsByOrgId(String reportingOrganizationId) {
        return excessManager.getExcessReportsByOrgId(reportingOrganizationId);
    }

    @Override
    public List<Excess> getExcessRequestsByOrgId(String requestingOrganizationId) {
        return excessManager.getExcessRequestsByOrgId(requestingOrganizationId);
    }

    @Override
    public List<Excess> getAllActiveExcessReports() {
        return excessManager.getAllActiveExcessReports();
    }

    @Override
    public List<Excess> getAllExcessRequests() {
        return excessManager.getAllExcessRequests();
    }

    @Override
    public List<Excess> getExcessDelinquentLogBayRequests() {
        return excessManager.getExcessDelinquentLogBayRequests();
    }

    @Override
    public List<Excess> getExcessLogBayHistory() {
        return excessManager.getExcessLogBayHistory();
    }

    @Override
    public List<Excess> getExcessLogBayShippingStatus() {
        return excessManager.getExcessLogBayShippingStatus();
    }

    @Override
    public List<PotentialExcess> getPotentialExcessByOrgId(String orgId) {
        return excessManager.getPotentialExcessByOrgId(orgId);
    }

    @Override
    public List<Excess> getMyExcessReportsWithActiveRequests(String myOrganizationId) {
        return excessManager.getMyExcessReportsWithActiveRequests(myOrganizationId);
    }

    @Override
    public List<Excess> getActiveExcessRequestsFromCustomers(String orgId) {
        return excessManager.getActiveExcessRequestsFromCustomers(orgId);
    }

    @Override
    public Excess acceptExcessRequestFromCustomer(Excess excess, Integer reportIndex, Integer requestIndex) {
        return excessManager.acceptExcessRequestFromCustomer(excess, reportIndex, requestIndex);
    }

    @Override
    public Excess rejectExcessRequestFromCustomer(Excess excess, Integer reportIndex, Integer requestIndex) {
        return excessManager.rejectExcessRequestFromCustomer(excess, reportIndex, requestIndex);
    }

    @Override
    public List<Excess> searchExcessItems(String searchString,
                                          Boolean hasQuantityAvailable,
                                          Boolean isActive,
                                          String requestorsOrganizationId,
                                          String requestorsMilSvcId) {
        return excessManager.textSearch(searchString, hasQuantityAvailable, isActive, requestorsOrganizationId, requestorsMilSvcId);
    }

    @Override
    public Excess adjustExcessQty(Excess excess) {
        return excessManager.adjustExcessQty(excess.getId(), excess.reportedQty);
    }

    @Override
    public Excess returnToDRMO(Excess excess) {
        return excessManager.shipToDRMO(excess);
    }

    @Override
    public Excess cancelExcessRequest(String excessId) {
        return excessManager.cancelExcessRequest(excessId);
    }

    @Override
    public Excess requestExcess(Excess excess) {
        return excessManager.requestExcess(excess);
    }

    @Override
    public Excess reportExcess(PotentialExcess potentialExcess,
                               String serviceId) {
        return excessManager.reportExcess(potentialExcess, serviceId);
    }


}
