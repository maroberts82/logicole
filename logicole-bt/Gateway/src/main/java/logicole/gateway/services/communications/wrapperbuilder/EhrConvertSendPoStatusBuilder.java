package logicole.gateway.services.communications.wrapperbuilder;

import logicole.common.datamodels.communications.ehr.*;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.product.Offer;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;

import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.product.OfferService;

import java.io.IOException;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrConvertSendPoStatusBuilder implements IEhrRequestWrapperBuilder {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private OrganizationService organizationService;
    @Inject
    private OfferService offerService;

    @Override
    public EhrRequestWrapper buildWrapper(EhrRequest request) throws ApplicationException {
        DmlssEhrPurchaseOrderStatus dmlssEhrPoS = null;

        EhrRequestWrapper wrapper = new EhrRequestWrapper();
        wrapper.request = request;
        wrapper.requestRecord = new EhrRequestQueueRecord();
        wrapper.dmlssHosts = organizationService.getDmlssHostList();

        try {
            dmlssEhrPoS = jsonUtil.deserialize(wrapper.request.argumentList.get(0), DmlssEhrPurchaseOrderStatus.class);
        } catch (IOException ex) {
            throw new ApplicationException("Error deserializing purchase order status from DMLSS", ex);
        }

        for (DmlssEhrPurchaseOrderStatusLine dmlssEhrPoSLine : dmlssEhrPoS.OrderLineStatuses) {
            String itemId = getOfferEnterpriseProductIdentifier(dmlssEhrPoS.Dodaac,
                    dmlssEhrPoS.CustomerAccountId,
                    dmlssEhrPoSLine.ItemId);

            if (itemId == null) {
                itemId = dmlssEhrPoSLine.ItemId;
            }

            wrapper.itemIds.put(dmlssEhrPoSLine.OrderLineNumber, itemId);
        }
        return wrapper;
    }



    public String getOfferEnterpriseProductIdentifier(String dodaac,
                                                      String customerId,
                                                      String siteItemIdentifier) {
        String id = null;
        EhrSiteCustomer ehrSiteCustomer = organizationService.findBySiteCustomerOrgId(dodaac,customerId);
        if (ehrSiteCustomer == null){
            throw new RuntimeException(String.format("There was no EHR Site Customer for org %s, customerID %s", dodaac, customerId));
        }
        if (StringUtil.safeEquals(ehrSiteCustomer.sendItemCatalogEnabledFlag, "Y")) {
            List<Offer> offers = offerService.findActiveEHROffersBySiteItemIdentifier(dodaac, customerId, siteItemIdentifier);

            if (offers != null && !offers.isEmpty()) {
                Offer offer = offers.get(0);
                id = offer.enterpriseProductIdentifier;
            }
        }
        return id;
    }

}
