package logicole.common.datamodels.sale.seller;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.user.CurrentUserBtRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserSellerAccount extends PersistedEntity {
        public CurrentUserBtRef userRef = new CurrentUserBtRef();
        public String accountNumber;
        public SellerRef sellerRef;
        public BuyerRef buyerRef;
}
