package logicole.common.datamodels.order.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.sale.seller.SellerTypeOrderConfiguration;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartSellerItemsDTO {
    public String sellerName;
    public String sellerId;
    public String sellerType;
    public Boolean isNonReimbursable;
    public SellerTypeOrderConfiguration sellerTypeOrderConfiguration = new SellerTypeOrderConfiguration();
    public List<String> exceptions = new ArrayList<>();
    public List<CartItem> items = new ArrayList<>();
}
