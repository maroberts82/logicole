package logicole.gateway.services.communications.wrapperbuilder;

import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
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
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrPOWrapperBuilder implements IEhrRequestWrapperBuilder {

    @Inject
    private OrganizationService organizationService;
    @Inject
    private OfferService offerService;
    @Inject
    private JSONUtil jsonUtil;

    @Override
    public EhrRequestWrapper buildWrapper(EhrRequest request) throws ApplicationException {

        EhrPurchaseOrder ehrPo;
        EhrRequestWrapper wrapper = new EhrRequestWrapper();
        wrapper.request = request;
        wrapper.requestRecord = new EhrRequestQueueRecord();
        wrapper.dmlssHosts = organizationService.getDmlssHostList();

        if (request.requestType == EEhrRequestType.CONVERT_ORDER_AND_SEND_TO_DMLSS) {
            try {
                ehrPo = jsonUtil.deserialize(wrapper.request.argumentList.get(0), EhrPurchaseOrder.class);
            } catch (IOException ex) {
                throw new ApplicationException("Error deserializing purchase order from GENESIS", ex);
            }

            for (EhrPurchaseOrderLine ehrLine : ehrPo.orderLines) {
                String itemId = getItemId(ehrPo.dodaac, ehrPo.customerAccountId, ehrLine.itemId);

                if (itemId == null) {
                    itemId = ehrLine.itemId;
                }

                wrapper.itemIds.put(ehrLine.orderLineNumber, itemId);
            }
        }
        return wrapper;
    }

    private String getItemId(String dodaac, String customerId, String enterpriseProductId) {
        String siteItemId = null;

        EhrSiteCustomer ehrSiteCustomer = organizationService.findBySiteCustomerOrgId(dodaac,customerId);
        if (ehrSiteCustomer == null){
            throw new RuntimeException(String.format("There was no EHR Site Customer for org %s, customerID %s", dodaac, customerId));
        }

        if (StringUtil.safeEquals(ehrSiteCustomer.sendItemCatalogEnabledFlag, "Y")){
            List<Offer> offers = offerService.findActiveEHROffersByEnterpriseProductIdentifier(dodaac,
                customerId, enterpriseProductId);

        if (offers != null && !offers.isEmpty() ) {
            Offer offer = offers.get(0);
                siteItemId = offer.siteItemIdentifier;
        }
    }
        return siteItemId;
    }

}
