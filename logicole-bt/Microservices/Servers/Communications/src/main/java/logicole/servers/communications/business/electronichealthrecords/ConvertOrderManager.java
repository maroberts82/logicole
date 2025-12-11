package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.*;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrder;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrderLine;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatusLine;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ConvertOrderManager extends BaseManager {
    @Inject
    private EhrEndpointManager ehrEndpointManager;

    public DmlssEhrPurchaseOrder convertToDmlssPurchaseOrder(EhrPurchaseOrder ehrOrder, Map<Integer, String> itemIds) {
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
            String itemId = itemIds.get(ehrLine.orderLineNumber);

            if (itemId == null) {
                itemId = ehrLine.itemId;
            }

            dmlssLine.ItemId = itemId;
            dmlssOrder.OrderLines.add(dmlssLine);
        }

        return dmlssOrder;
    }

    public PurchaseOrderStatus convertPurchaseOrderStatus(DmlssEhrPurchaseOrderStatus dmlssPoStatus,
                                                             Map<Integer, String> itemIds) {
        EhrEndpoint ehrEndpoint = ehrEndpointManager.getEhrEndpoint();
        boolean orderLineCommentIsEnabled = false;
        if (Objects.nonNull(ehrEndpoint.orderLineCommentIsEnabled)) {
            orderLineCommentIsEnabled = ehrEndpoint.orderLineCommentIsEnabled;
        }

        PurchaseOrderStatus poStatus = new PurchaseOrderStatus();
        poStatus.dodaac = dmlssPoStatus.Dodaac;
        poStatus.messageIdentifier = dmlssPoStatus.MessageIdentifier;
        poStatus.purchaseOrderNumber = dmlssPoStatus.PurchaseOrderNumber;
        poStatus.purchaseOrderStatusType = dmlssPoStatus.PurchaseOrderStatusType;
        poStatus.customerAccountId = dmlssPoStatus.CustomerAccountId;
        poStatus.orderDate = dmlssPoStatus.OrderDate;

        for (DmlssEhrPurchaseOrderStatusLine dmlssLine: dmlssPoStatus.OrderLineStatuses) {
            PurchaseOrderStatusLine ehrLine = new PurchaseOrderStatusLine();
            ehrLine.orderLineNumber = dmlssLine.OrderLineNumber;

//            String entProdId = ehrItemSyncManager.getEntProdIdForItemId(poStatus.dodaac,
//                poStatus.customerAccountId,
//                dmlssLine.ItemId);
            String entProdId = itemIds.get(ehrLine.orderLineNumber);

            if (StringUtil.isEmptyOrNull(entProdId)) {
                entProdId = dmlssLine.ItemId;
            }

            ehrLine.itemId = entProdId;
            ehrLine.packCd = dmlssLine.PackCd;
            ehrLine.price = dmlssLine.Price;
            ehrLine.orderQty = dmlssLine.OrderQty;
            ehrLine.acknowledgedQty = dmlssLine.AcknowledgedQty;
            ehrLine.shipQty = dmlssLine.ShipQty;
            ehrLine.remainingQty = dmlssLine.RemainingQty;
            ehrLine.orderLineStatus = dmlssLine.OrderLineStatus;

            if (orderLineCommentIsEnabled) {
                ehrLine.orderLineComment = dmlssLine.OrderLineComment;
            }
            poStatus.orderLineStatuses.add(ehrLine);
        }

        return poStatus;
    }
}
