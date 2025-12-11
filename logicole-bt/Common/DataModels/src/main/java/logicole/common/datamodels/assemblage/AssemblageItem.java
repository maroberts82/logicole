package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssemblageItem extends PersistedEntity implements IReferencedData {

    public String id;
    public AssemblageRef assemblageRef;
    public AuthoritativeAssemblageProductRef authoritativeAssemblageProductRef;
    public Integer minimumQuantityAllowance;
    public Integer previousQuantityAllowance;
    public Integer onHandQuantity;
    @BsonIgnore
    public Integer dueInQuantity = 0;
    public ItemRef itemRef;
    public CommodityCodeRef commodityCodeRef;
    public Boolean isCommingled;
    public CommingledRef commingledRef;
    public String commingledNote;
    public Integer commingledQuantity;
    public Boolean isCritical;
    public CriticalRef criticalRef;
    public Integer criticalQuantity;
    public String criticalNote;
    public Boolean isDeferred;
    public DeferredRef deferredRef;
    public String deferredNote;
    public Integer deferredQuantity;
    public String associatedSupportItemsOfEquipmentType;
    public String medicalUnitAssemblageGroupCode;
    @LcJsonFormatDate
    public Date allowanceUpdateDate;
    public CatalogRef catalogRef;
    public List<ChangeLog> changeLog = new ArrayList<>();
    public Integer primeRatio;
    public Integer subRatio;
    public AssemblageItemRef primeItemRef;
    public List<AssemblageItemRef> endItemRef = new ArrayList<>();
    public List<AssemblageItemRef> supportItemRef = new ArrayList<>();
    public String expirationType;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AssemblageItemRef getRef() {
        AssemblageItemRef ref = new AssemblageItemRef();
        ref.id = getId();
        ref.minimumQuantityAllowance = minimumQuantityAllowance;
        ref.isCommingled = isCommingled;
        ref.commodityCodeRef = commodityCodeRef;
        ref.expirationType = expirationType;
        return ref;
    }
}
