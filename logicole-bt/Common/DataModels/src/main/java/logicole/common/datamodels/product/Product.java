package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.classification.RiskLevel;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Product extends PersistedEntity implements IReferencedData {

    // If this becomes to cumbersome, create a separate ProductAsset object

    public String catalogNumber;
    public String modelNumber;
    public Capacity capacity;
    public List<Specification> specifications;

    // *******************
    // ME relevant fields:
    public Integer lifeExpectancyInYears;
    // public ERiskFactor riskFactor;       // Amy 4/16
    public RiskLevel riskLevel;             // Amy 4/16
    public ManufacturerRef manufacturerRef;
    public NomenclatureRef nomenclatureRef;
    public CommodityClass commodityClass;   // shouldn't this be a ref?  Amy 4/16
    // public CommonModelRef commonModelRef;   // added by Amy 4/16
    // CommonModel has been removed. Should this be a string instead?

    // lots of ECRI-based fields missing, Amy 4/16
    // *******************


    public String enterpriseProductIdentifier;
    public String enterpriseProductIdentifierType;
    public String longItemDescription;
    public String shortItemDescription;
    public String manufacturer;
    public String manufacturerCatalogNumber;
    public String ndc;
    public String implant;
    public String latexCode;
    public String hcpcsCode;
    public String preferredProductIndicator;
    public String controlledItemIndicator;
    public Integer unspscCode;
    public List<PackagingDetail> packaging;
    public String commodityType;
    public String nsn;

    @BsonIgnore
    public boolean isPreferredItem;

    @BsonIgnore
    public boolean isControlledItem;

    @Override
    @BsonIgnore
    @JsonIgnore
    public ProductRef getRef() {
        ProductRef ref = new ProductRef();
        ref.id = this.getId();
        return ref;
    }

}
