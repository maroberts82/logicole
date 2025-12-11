package logicole.common.datamodels.order.order;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.user.CurrentUserBtRef;

import java.util.Date;

public class OrderItemHistory {
    public String id;
    public MonetaryValue price;
    public Integer quantity;
    public String reason;
    public Date createdDate;
    public Boolean isIssuedtoInventory;
    public CurrentUserBtRef userRef = new CurrentUserBtRef();

}
