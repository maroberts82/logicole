package logicole.gateway.services.communications;

import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrder;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderLine;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrder;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrderLine;
import logicole.common.datamodels.product.Offer;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.product.OfferService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrRequestFactoryService {

    @Inject
    private OrganizationService organizationService;
    @Inject
    private OfferService offerService;
    @Inject
    private JSONUtil jsonUtil;

    public EhrRequest createIdOnlyRequest(String requestId, EEhrRequestType type) {

        EhrRequest request = new EhrRequest();
        request.requestId = requestId;
        request.requestType = type;

        return request;
    }

    public EhrRequest createRequest(String requestId, EEhrRequestType type, List<String> values) {

        EhrRequest request = new EhrRequest();
        request.requestId = requestId;
        request.requestType = type;
        request.argumentList = values;

        return request;
    }

    public EhrRequest createRequest(EhrPurchaseOrder purchaseOrder, String requestId) throws ApplicationException {

        EhrRequest request = new EhrRequest();
        request.requestId = requestId;
        request.requestType = EEhrRequestType.CONVERT_ORDER_AND_SEND_TO_DMLSS;

        try {
            String poString = jsonUtil.serialize(purchaseOrder);
            request.argumentList.add(poString);
        } catch (IOException ex) {
            throw new ApplicationException("failed to serialize PurchaseOrger", ex);
        }

        return request;
    }

    DmlssEhrPurchaseOrder createDmlssPurchaseOrder(EhrPurchaseOrder ehrOrder) {
        DmlssEhrPurchaseOrder dmlssOrder = new DmlssEhrPurchaseOrder();
        dmlssOrder.Dodaac = ehrOrder.dodaac;
        dmlssOrder.CustomerAccountId = ehrOrder.customerAccountId;
        dmlssOrder.OrderDate = ehrOrder.orderDate;
        dmlssOrder.PurchaseOrderNumber = ehrOrder.purchaseOrderNumber;
        dmlssOrder.OrderLines = new ArrayList<>();
        for (EhrPurchaseOrderLine ehrLine : ehrOrder.orderLines) {
            DmlssEhrPurchaseOrderLine dmlssLine = new DmlssEhrPurchaseOrderLine();
            dmlssLine.OrderLineNumber = ehrLine.orderLineNumber;
            dmlssLine.OrderQty = ehrLine.orderQty;
            dmlssLine.PackCd = ehrLine.packCd;
            String itemId = getItemId(ehrOrder.dodaac,
                    ehrOrder.customerAccountId,
                    ehrLine.itemId);
            if (itemId == null) {
                itemId = ehrLine.itemId;
            }
            dmlssLine.ItemId = itemId;
            dmlssOrder.OrderLines.add(dmlssLine);
        }
        return dmlssOrder;

    }

    String getItemId(String dodaac, String customerId, String enterpriseProductId) {
        String siteItemId = null;

        EhrSiteCustomer ehrSiteCustomer = organizationService.findBySiteCustomerOrgId(dodaac,customerId);
        if (ehrSiteCustomer == null){
            throw new RuntimeException(String.format("There was no EHR Site Customer for org %s, customerID %s", dodaac, customerId));
        }

        if (StringUtil.safeEquals(ehrSiteCustomer.sendItemCatalogEnabledFlag, "Y")){
            List<Offer> offers = offerService.findActiveEHROffersByEnterpriseProductIdentifier(dodaac,
                    customerId, enterpriseProductId);

            if (offers != null && !offers.isEmpty()) {
                Offer offer = offers.get(0);
                siteItemId = offer.siteItemIdentifier;
            }
        }
        return siteItemId;
    }


}
