package logicole.servers.receipt.business;


import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.receipt.DueIn;
import logicole.common.datamodels.receipt.DueinBusinessEvent;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.receipt.dao.ConfigurationDao;
import logicole.servers.receipt.dao.DueInDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;

@ApplicationScoped
public class DueInManager extends BaseManager {

    @Inject
    private DueInDao dueInDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private ConfigurationDao configurationDao;

    @Inject
    private BusinessEventProcessor businessEventProcessor;

    public DueIn addDueIn(DueIn dueIn) {
        return businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.Receipt;
            businessEvent.businessEventType = EBusinessEventType.NEW_DUEIN;
            if (dueIn.createdBy == null || dueIn.createdBy.isEmpty()) {
                dueIn.createdBy = requestData.getCurrentUserRef().fullName;
                dueIn.createdDate = new Date();
            }
            DueIn eventDuein = updateBusinessEvent(dueIn, businessEvent, "Duein Created");
            return dueInDao.insert(eventDuein);
        });
    }

    public List<DueIn> addDueIns(List<DueIn> dueIns) {
        List<DueIn> dueInsResponse = new ArrayList<>();
        for (DueIn dueIn : dueIns) {
            DueIn dueInResponse = addDueIn(dueIn);
            dueInsResponse.add(dueInResponse);
        }
        return dueInsResponse;
    }

    public List<DueIn> getDueInsByBuyerId(String id) {
        return dueInDao.getDueInsByBuyerId(id);
    }

    public List<DueIn> getDueInsBySellerId(String id) {
        return dueInDao.getDueInsBySellerId(id);
    }

    public List<DueIn> getAllDueIns() {
        return dueInDao.getAllDueIns();
    }

    public List<DueIn> getDueInsByPartialEnterpriseProductIdentifier(String partialProductIdentifier) {
        return dueInDao.getDueInsByPartialEnterpriseProductIdentifier(partialProductIdentifier);
    }

    public DueIn getDueInById(String id) {
        return dueInDao.findById(id);
    }

    public DueIn changeDueInQuantity(String id, Integer quantity) {
        DueIn dueIn = dueInDao.findById(id);
       // if (dueIn.quantity + quantity > 0) {
            dueIn.quantity = dueIn.quantity + quantity;
            dueInDao.update(dueIn);
       /* } else if (dueIn.quantity + quantity == 0) {
            dueInDao.delete(dueIn);
            return null;
        }*/
        return dueIn;
    }

    public void deleteDueIn(String id) {
        dueInDao.deleteById(id);
    }

    public void deleteDueInByOrderId(String orderId) {
        List<DueIn> dueIns = dueInDao.getDueInsByOrderId(orderId);
        for (DueIn dueInDO : dueIns) {
            deleteDueIn(dueInDO.getId());
        }
    }

    public DueIn changeDueInQuantityByOrderLineId(String id, Integer quantity) {
        DueIn dueIn = dueInDao.getDueInByOrderLineId(id);
        return changeDueInQuantity(dueIn.getId(), quantity);
    }

    public DueIn updateDueInQuantityByOrderLineId(String id, Integer quantity) {
        DueIn dueIn = dueInDao.getDueInByOrderLineId(id);

  /*      if (quantity == 0) {
            dueInDao.deleteById(dueIn.getId());
            return null;
        } else {*/
          if (dueIn != null) {
              dueIn.quantity = quantity;
              dueInDao.update(dueIn);
          }
      //  }

        return dueIn;

    }

    public DueIn updateDueInPriceByOrderLineId(String id, MonetaryValue price){
        DueIn dueIn = dueInDao.getDueInByOrderLineId(id);
        if (dueIn != null) {
            dueIn.price = price;
            dueInDao.update(dueIn);
        }
        return dueIn;
    }

    public Integer getSumDueInQuantityByProduct(String productIdentifier, String buyerId) {
        List<DueIn> dueInList = dueInDao.getDueInListbyProductId(productIdentifier, buyerId);
        int quantitySum;
        if (dueInList == null || dueInList.isEmpty()) {
            quantitySum = 0;
        } else {
            quantitySum = dueInList.stream().mapToInt(orderItem -> (orderItem).quantity).sum();
        }
        return quantitySum;

    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        return config != null ? config.value : null;
    }
    
    public ESearchEngine getDueInSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue("dueInSearchEngine"));
    }
    
    public SearchResult<DueIn> getDueInsBySearch(SearchInput searchInput) {
    	SearchResult<DueIn> searchResult = new SearchResult<>();

    	//TODO: after ancestry is added to buyerRef, will uncomment the following line
      //  searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("dueInTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("dueInTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("dueInTextSearchFields"));
        int limitResult = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("dueInSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("dueInTextSearchSortFields"));

        List<Document> rtnDocs = dueInDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limitResult, sort);
        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, DueIn.class, searchResult);

        return searchResult;
    }

    public List<DueIn> getBuyerDueInsForItem(String buyerId, String itemId) {
        return dueInDao.getDueInsByBuyerIdAndItemId(buyerId, itemId);
    }

    public DueIn updateDueInPrice(String id, MonetaryValue newPrice) {
        DueIn dueIn = dueInDao.findById(id);

        if (!Objects.isNull(dueIn)) {
            dueIn.price = newPrice;
        }
        dueInDao.update(dueIn);
        return dueIn;
    }

    private DueIn updateBusinessEvent(DueIn dueIn, BusinessEventHistory businessEvent, String action) {
        businessEvent.documentId = dueIn.documentNumber;
        businessEvent.itemRef = dueIn.catalog.itemRef;
        DueinBusinessEvent dueinBusinessEvent = new DueinBusinessEvent();
        dueinBusinessEvent.action = action;
        dueinBusinessEvent.dueIn = dueIn;
        businessEvent.dueinBusinessEvent = dueinBusinessEvent;
        return dueIn;
    }

    public DueIn getDueInByDocumentNumber(String documentNumber, String buyerId, String fulfillmentRefOrderLineItemId) {
        return dueInDao.getDueInByDocumentNumber(documentNumber, buyerId, fulfillmentRefOrderLineItemId);
    }

    public DueIn updateDueInDeliveryListProcessStatus(DueIn dueIn) {
        return dueInDao.update(dueIn);
    }


}

