package logicole.common.datamodels.sale.fulfillment;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.user.CurrentUserBtRef;

import java.util.Date;

public class FulfillmentHistory {
    public String id;
    public MonetaryValue price;
    public Integer quantity;
    public String reason;
    public Date createdDate;
    public CurrentUserBtRef userRef = new CurrentUserBtRef();

}
