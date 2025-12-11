package logicole.apis.dmlss;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.dmlss.LegacyDmlssHistory;
import logicole.common.datamodels.dmlss.transactionhistory.EquipmentArchiveTransactions;
import logicole.common.datamodels.dmlss.transactionhistory.LegacyTransactionCode;
import logicole.common.datamodels.dmlss.transactionhistory.TransactionHistorySearchInput;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.search.request.DmlesSearchRequest;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/legacyDmlssHistory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ILegacyDmlssHistoryMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findById")
    LegacyDmlssHistory findById(@QueryParam("id") String id);

    @POST
    @Path("/getSearchResults")
    SearchResult<LegacyDmlssHistory> getSearchResults(SearchInput searchInput);

    @GET
    @Path("/getSearchEngine")
    ESearchEngine getSearchEngine();

    @POST
    @Path("/getEquipmentArchiveTransactionsSearchResults")
    SearchResult<EquipmentArchiveTransactions> getEquipmentArchiveTransactionsSearchResults(SearchInput searchInput);

    @POST
    @Path("/buildEquipmentArchiveTransactionsESSearchRequest")
    DmlesSearchRequest buildEquipmentArchiveTransactionsESSearchRequest(TransactionHistorySearchInput searchInput, @QueryParam("projectAll") boolean projectAll);

    @GET
    @Path("/findTransactionCodeByCode")
    LegacyTransactionCode findTransactionCodeByCode(@QueryParam("transactionCode") String transactionCode);

    @GET
    @Path("/getTransactionCodes")
    List<LegacyTransactionCode> getTransactionCodes();

    @GET
    @Path("/buildFindEquipmentArchiveTransactionBySerial")
    DmlesSearchRequest buildFindEquipmentArchiveTransactionBySerial(@QueryParam("transactionSerial") String transactionSerial,
                                                               @QueryParam("dodaac") String dodaac,
                                                               @QueryParam("documentNumber") String documentNumber);

    @POST
    @Path("buildMaterielManagementArchiveTransactionsESSearchRequest")
    DmlesSearchRequest buildMaterielManagementArchiveTransactionsESSearchRequest(
            TransactionHistorySearchInput searchInput,
            @QueryParam("projectAll") boolean projectAll);

    @POST
    @Path("buildMaterielManagementArchiveTransactionESSearchRequestForIdSearch")
    DmlesSearchRequest buildMaterielManagementArchiveTransactionESSearchRequestForIdSearch(@QueryParam("id") String id);
}
