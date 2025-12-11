package logicole.gateway.services.dmlss;

import io.swagger.annotations.Api;
import logicole.common.datamodels.dmlss.LegacyDmlssHistory;
import logicole.common.datamodels.dmlss.transactionhistory.EquipmentArchiveTransactions;
import logicole.common.datamodels.dmlss.transactionhistory.LegacyMaterialManagementHistory;
import logicole.common.datamodels.dmlss.transactionhistory.LegacyTransactionCode;
import logicole.common.datamodels.dmlss.transactionhistory.TransactionHistorySearchInput;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.ArchiveOrganization;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"legacyDmlssHistory"})
@ApplicationScoped
@Path("/legacyDmlssHistory")

public class LegacyDmlssHistoryRestApi extends ExternalRestApi<LegacyDmlssHistoryService> {

    @GET
    @Path("/findArchiveECNsByTransactionSerial")
    public String findArchiveECNsByTransactionSerial(@QueryParam("transactionSerial") String transactionSerial,
                                                     @QueryParam("dodaac") String dodaac,
                                                     @QueryParam("documentNumber") String documentNumber) {
        return service.findArchiveECNsByTransactionSerial(transactionSerial, dodaac, documentNumber);
    }

    @GET
    @Path("/findById")
    public LegacyDmlssHistory findById(@QueryParam("id") String id) {
        return service.findById(id);
    }

    @POST
    @Path("/getSearchResults")
    public SearchResult<LegacyDmlssHistory> getSearchResults(SearchInput searchInput) {
        return service.getSearchResults(searchInput);
    }

    @POST
    @Path("/getEquipmentArchiveTransactionsSearchResults")
    public String getEquipmentArchiveTransactionsSearchResults(TransactionHistorySearchInput searchInput) {
        return service.getEquipmentArchiveTransactionsSearchResults(searchInput);
    }

    @GET
    @Path("/findTransactionCodeByCode")
    public LegacyTransactionCode findTransactionCodeByCode(@QueryParam("transactionCode") String transactionCode) {
        return service.findTransactionCodeByCode(transactionCode);
    }

    @GET
    @Path("/getTransactionCodes")
    public List<LegacyTransactionCode> getTransactionCodes() {
        return service.getTransactionCodes();
    }

    @GET
    @Path("/getArchiveOrganizationByIdentifier")
    public ArchiveOrganization getArchiveOrganizationByIdentifier(@QueryParam("identifier") String identifier) {
        return service.getArchiveOrganizationByIdentifier(identifier);
    }

    @POST
    @Path("/getMaterielManagementArchiveTransactionsSearchResults")
    public String getMaterielManagementArchiveTransactionsSearchResults(TransactionHistorySearchInput searchInput) {
        return service.getMaterielManagementArchiveTransactionsSearchResults(searchInput);
    }

    @POST
    @Path("getMaterielManagementArchiveTransactionDetailResultById")
    public LegacyMaterialManagementHistory getMaterielManagementArchiveTransactionDetailResultById(@QueryParam("id") String id) {
        return service.getMaterielManagementArchiveTransactionDetailResultById(id);
    }
}
