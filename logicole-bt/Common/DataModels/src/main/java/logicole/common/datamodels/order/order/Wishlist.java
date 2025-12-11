package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Wishlist extends PersistedEntity {
    public String name;
    public String buyerIdentifier;
    public String userIdentifier;
    public List<WishlistItem> customerItemSourcings = new ArrayList<>();
}
