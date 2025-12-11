package logicole.servers.receipt;


import logicole.apis.receipt.IDueInMicroserviceApi;
import logicole.apis.receipt.IReceiptMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.VersionInformation;
import logicole.common.datamodels.receipt.DueIn;
import logicole.common.servers.servers.Microservice;
import logicole.servers.receipt.business.DueInManager;
import logicole.servers.receipt.business.ReceiptManager;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;


@ApplicationScoped
public class DueInMicroservice extends Microservice implements IDueInMicroserviceApi {


    @Inject
    private DueInManager dueInManager;

    public DueInMicroservice(){super ("DueIn");}

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = dueInManager;
    }

    @Override
    public DueIn addDueIn(DueIn dueIn) {
        return dueInManager.addDueIn(dueIn);
    }

    @Override
    public List<DueIn>  addDueIns(List<DueIn> dueIns) {
        return dueInManager.addDueIns(dueIns);
    }

    @Override
    public List<DueIn> getDueInsByBuyerId(String id) {
        return dueInManager.getDueInsByBuyerId(id);
    }

    @Override
    public List<DueIn> getDueInsBySellerId(String id) {
        return dueInManager.getDueInsBySellerId(id);
    }

    @Override
    public List<DueIn> getDueInsByPartialEnterpriseProductIdentifier(String partialProductIdentifier) {
        return dueInManager.getDueInsByPartialEnterpriseProductIdentifier(partialProductIdentifier);
    }

    @Override
    public List<DueIn> getAllDueIns() {
        return dueInManager.getAllDueIns();
    }

    @Override
    public DueIn changeDueInQuantity(String id, Integer quantity) {
        return dueInManager.changeDueInQuantity(id,quantity);
    }

    @Override
    public void deleteDueInByOrderId(String orderId) {
        dueInManager.deleteDueInByOrderId(orderId);
    }

    @Override
    public DueIn changeDueInQuantityByOrderLineId(String id, Integer quantity) {
        return dueInManager.changeDueInQuantityByOrderLineId(id, quantity);
    }

    @Override
    public DueIn updateDueInQuantityByOrderLineId(String id, Integer quantity) {
        return dueInManager.updateDueInQuantityByOrderLineId(id,quantity);
    }

    @Override
    public DueIn updateDueInPriceByOrderLineId(String id, MonetaryValue price){
        return dueInManager.updateDueInPriceByOrderLineId(id, price);
    }

    @Override
    public Integer getSumDueInQuantityByProduct(String productIdentifier, String buyerId) {
        return dueInManager.getSumDueInQuantityByProduct(productIdentifier, buyerId);
    }

	@Override
	public ESearchEngine getDueInSearchEngine() {
		return dueInManager.getDueInSearchEngine();
	}

	@Override
	public SearchResult<DueIn> getDueInSearchResults(SearchInput searchInput) {
    	return dueInManager.getDueInsBySearch(searchInput);
	}

    @Override
    public List<DueIn> getBuyerDueInsForItem(String buyerId, String itemId) {
        return dueInManager.getBuyerDueInsForItem(buyerId, itemId);
    }

    @Override
    public DueIn getDueInByDocumentNumber(String documentNumber, String buyerId, String fulfillmentRefOrderLineItemId) {
        return dueInManager.getDueInByDocumentNumber(documentNumber, buyerId, fulfillmentRefOrderLineItemId);
    }


    @Override
    public DueIn updateDueInDeliveryListProcessStatus(DueIn dueIn) {
        return dueInManager.updateDueInDeliveryListProcessStatus(dueIn);
    }
}
