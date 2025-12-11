package logicole.servers.order.business;

import logicole.common.datamodels.communications.ordering.PurchasingStatusWrapper;
import logicole.common.datamodels.order.order.OrderItem;
import logicole.common.datamodels.order.order.OrderItemStatusCode;
import logicole.common.datamodels.order.order.PurchasingStatus;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.order.dao.OrderItemDao;
import logicole.servers.order.dao.OrderItemStatusCodeDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.sql.Array;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class OrderIngestManager extends BaseManager {
    @Inject
    private OrderItemDao orderItemDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private ObjectMapper mapper;
    @Inject
    private OrderItemStatusCodeDao orderItemStatusCodeDao;

    @PostConstruct
    public void postConstruct() {
        this.setDatabaseProperties("order");
    }

    public List<PurchasingStatus> ingestOrderItemStatus(PurchasingStatusWrapper purchasingStatusWrapper) {
        List<PurchasingStatus> purchasingStatusList = new ArrayList<>();

        purchasingStatusWrapper.statusList.forEach(orderItemStatus -> {
            OrderItem orderItem = null;
            // find the corresponding OrderItem
            if (Objects.isNull(orderItemStatus.documentNumber)) {
                int orderLineNumber = 0;
                if (StringUtil.isNumericString(orderItemStatus.contractLineItemNumber, orderItemStatus.contractLineItemNumber.length())) {
                    orderLineNumber = stringUtil.convertStringToInteger(orderItemStatus.contractLineItemNumber, 0);
                }
                if (orderLineNumber > 0) {
                    orderItem = orderItemDao.getOrderItemByContractInformation(orderItemStatus.contractNumber, orderItemStatus.callNumber, orderLineNumber);
                }
            } else {
                orderItem = orderItemDao.getOrderItemByDocumentNumber(orderItemStatus.documentNumber);
            }

            if (Objects.nonNull(orderItem)) {
                PurchasingStatus purchasingStatus = new PurchasingStatus();
                purchasingStatus.purchasingStatusDTO = orderItemStatus;
                purchasingStatus.user = "S__DCM";
                purchasingStatus.purchasingStatusDTO.createdDate = new Date();
                OrderItemStatusCode orderItemStatusCode = orderItemStatusCodeDao.getStatusByCode(orderItemStatus.statusCode);
                if (Objects.nonNull(orderItemStatusCode)) {
                    purchasingStatus.statusDescription = orderItemStatusCode.statusDescription;
                };
                purchasingStatusList.add(purchasingStatus);
                // add orderItemStatus to the fetched orderItem
                orderItemDao.addOrderItemStatus(orderItem.getId(), purchasingStatus);
            }
            // todo what do we do when there's no match found or there's an error?  How do we alert that an inbound message
            //   failed to be processed?
        });

        return purchasingStatusList;

    }
}
