package logicole.common.datamodels.finance.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.product.Product;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FinanceItem {
    public Integer quantity; //required
    public MonetaryValue amount; //required
    public String documentNumber; //required
    public Integer lineNumber; //required
    public String fiscalYear; //required
    public Product product;
    public Item item;
    public ItemRef itemRef;
    public Catalog catalog;
    public boolean isReimbursable = true; //required
    public boolean isReversal = false; //required
    public boolean isStocked = false;
    public CommodityCodeRef commodityCodeRef; //required
    public FmFinanceItem fmFinanceItem;
    @JsonIgnore
    @BsonIgnore
    public List<String> errors = new ArrayList<>();

    @JsonIgnore
    @BsonIgnore
    public MonetaryValue getCost() {
        MonetaryValue cost;
        if (amount != null && quantity != 0) {
            cost = amount.multiply(quantity);
        } else {
            cost = new MonetaryValue();
        }
        return cost;
    }
}
