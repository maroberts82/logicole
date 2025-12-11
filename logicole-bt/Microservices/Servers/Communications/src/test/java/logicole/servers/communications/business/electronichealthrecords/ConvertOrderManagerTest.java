package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrder;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatusLine;
import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrder;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrderLine;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import org.jetbrains.annotations.NotNull;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ConvertOrderManagerTest {
    @InjectMocks
    private ConvertOrderManager mgr;

    @Mock
    private EhrEndpointManager ehrEndpointManager;

    @Test
    public void convertToDmlssPurchaseOrderTest() {
        DmlssEhrPurchaseOrder dmlssOrder = new DmlssEhrPurchaseOrder();
        EhrPurchaseOrder ehrOrder = new EhrPurchaseOrder();
        ehrOrder.orderLines = new ArrayList<>();
        ehrOrder.orderLines.add(new EhrPurchaseOrderLine());
        Map<Integer, String> itemIds = getItemIds();

        dmlssOrder = mgr.convertToDmlssPurchaseOrder(ehrOrder, itemIds);

        Assert.assertNotNull(dmlssOrder);
    }

    @Test
    public void convertPurchaseOrderStatusTest1() {
        PurchaseOrderStatus poStatus = new PurchaseOrderStatus();
        DmlssEhrPurchaseOrderStatus dmlssPoStatus = getDmlssEhrPurchaseOrderStatus();
        Map<Integer, String> itemIds = getItemIds();

        EhrEndpoint ehrEndpoint = new EhrEndpoint();
        ehrEndpoint.orderLineCommentIsEnabled = true;
        dmlssPoStatus.OrderLineStatuses.get(0).OrderLineComment = "this is the status";

        when(ehrEndpointManager.getEhrEndpoint()).thenReturn(ehrEndpoint);
        poStatus = mgr.convertPurchaseOrderStatus(dmlssPoStatus, itemIds);

        Assert.assertNotNull(poStatus);
        Assert.assertNotNull(poStatus.orderLineStatuses);
        Assert.assertNotNull(poStatus.orderLineStatuses.get(0));
        Assert.assertNotNull(poStatus.orderLineStatuses.get(0).orderLineComment);
    }

    @Test
    public void convertPurchaseOrderStatusTest2() {
        PurchaseOrderStatus poStatus = new PurchaseOrderStatus();
        DmlssEhrPurchaseOrderStatus dmlssPoStatus = getDmlssEhrPurchaseOrderStatus();
        Map<Integer, String> itemIds = getItemIds();

        EhrEndpoint ehrEndpoint = new EhrEndpoint();
        ehrEndpoint.orderLineCommentIsEnabled = false;

        when(ehrEndpointManager.getEhrEndpoint()).thenReturn(ehrEndpoint);
        poStatus = mgr.convertPurchaseOrderStatus(dmlssPoStatus, itemIds);

        Assert.assertNotNull(poStatus);
        Assert.assertNotNull(poStatus.orderLineStatuses);
        Assert.assertNotNull(poStatus.orderLineStatuses.get(0));
        Assert.assertNull(poStatus.orderLineStatuses.get(0).orderLineComment);
    }

    @Test
    public void convertPurchaseOrderStatusTest3() {
        PurchaseOrderStatus poStatus = new PurchaseOrderStatus();
        DmlssEhrPurchaseOrderStatus dmlssPoStatus = getDmlssEhrPurchaseOrderStatus();
        Map<Integer, String> itemIds = getItemIds();

        EhrEndpoint ehrEndpoint = new EhrEndpoint();
        ehrEndpoint.orderLineCommentIsEnabled = null;

        when(ehrEndpointManager.getEhrEndpoint()).thenReturn(ehrEndpoint);
        poStatus = mgr.convertPurchaseOrderStatus(dmlssPoStatus, itemIds);

        Assert.assertNotNull(poStatus);
        Assert.assertNotNull(poStatus.orderLineStatuses);
        Assert.assertNotNull(poStatus.orderLineStatuses.get(0));
        Assert.assertNull(poStatus.orderLineStatuses.get(0).orderLineComment);
    }

    @NotNull
    private Map<Integer, String> getItemIds() {
        Map<Integer, String> itemIds = new HashMap<>();
        itemIds.put(1, "ABC");
        return itemIds;
    }

    @NotNull
    private DmlssEhrPurchaseOrderStatus getDmlssEhrPurchaseOrderStatus() {
        DmlssEhrPurchaseOrderStatus dmlssPoStatus = new DmlssEhrPurchaseOrderStatus();
        dmlssPoStatus.OrderLineStatuses = new ArrayList<>();
        dmlssPoStatus.OrderLineStatuses.add(new DmlssEhrPurchaseOrderStatusLine());
        return dmlssPoStatus;
    }
}
