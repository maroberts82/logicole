package logicole.gateway.services.communications.wrapperbuilder;

import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatusLine;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.general.util.ObjectMapper;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.product.OfferService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrResubmitPOStatusWrapperBuilder implements IEhrRequestWrapperBuilder {
    @Inject
    private OrganizationService organizationService;
    @Inject
    private OfferService offerService;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private EhrConvertSendPoStatusBuilder ehrConvertSendPoStatusBuilder;

    @Override
    public EhrRequestWrapper buildWrapper(EhrRequest request) {
        EhrPurchaseOrderStatusHistory ehrPoSHistory = null;
        EhrRequestWrapper wrapper = new EhrRequestWrapper();
        wrapper.request = request;
        wrapper.requestRecord = new EhrRequestQueueRecord();
        wrapper.dmlssHosts = organizationService.getDmlssHostList();

        ehrPoSHistory = objectMapper.stringToJson(EhrPurchaseOrderStatusHistory.class, wrapper.request.argumentList.get(0));

        for (DmlssEhrPurchaseOrderStatusLine dmlssOrderStatusLine : ehrPoSHistory.dmlssOrderStatus.OrderLineStatuses) {
            String itemId = ehrConvertSendPoStatusBuilder.getOfferEnterpriseProductIdentifier(
                ehrPoSHistory.dmlssOrderStatus.Dodaac,
                ehrPoSHistory.dmlssOrderStatus.CustomerAccountId,
                dmlssOrderStatusLine.ItemId);

            if (itemId == null) {
                itemId = dmlssOrderStatusLine.ItemId;
            }

            wrapper.itemIds.put(dmlssOrderStatusLine.OrderLineNumber, itemId);
        }

        return wrapper;
    }
}
