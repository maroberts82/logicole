package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.sale.seller.SellerRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EnterpriseSourcing extends PersistedEntity implements IReferencedData {

    public String enterpriseSourcingIdentifier;
    public String enterpriseProductIdentifier;
    public String gtin;
    public Integer maximumOrderQuantity;
    public Integer minimumOrderQuantity;
    public Integer multipleOrderQuantity;
    public String nsn;
    public Integer packageQuantity;
    public String packageUnit;
    public String packageUnitText;
    public String packageUnitDescription;
    public MonetaryValue price;
    public String pricingAgreementIdentifier;
    public String pricingAgreementType;
    public Integer sellerPackageQuantity;
    public String sellerPackageUnit;
    public String sellerProductIdentifier;
    public String sellerProductIdentifierType;
    public SellerRef sellerRef;

    public List<MasterCatalogs> masterCatalogs = new ArrayList<>();

    public ItemRef itemRef ;

    @Override
    @BsonIgnore
    @JsonIgnore
    public EnterpriseSourcingRef getRef() {
        EnterpriseSourcingRef ref = new EnterpriseSourcingRef();
        ref.id = getId();
        ref.itemRef = itemRef;
        ref.sellerProductIdentifier = sellerProductIdentifier;
        ref.enterpriseSourcingIdentifier = enterpriseSourcingIdentifier;
        ref.nsn = nsn;
        ref.gtin = gtin;
        return ref;
    }

}
