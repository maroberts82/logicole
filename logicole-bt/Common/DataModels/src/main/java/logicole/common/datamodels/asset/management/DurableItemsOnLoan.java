package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DurableItemsOnLoan extends PersistedEntity implements IReferencedData {
    public Boolean isRenewed;

    public Integer quantity;

    public String loanByName;

    public CatalogRef catalogRef;
    public MedicalEquipmentAssetLoanRef equipmentLoanRef;

    @LcJsonFormatDate
    public Date lastInspectionDate;
    @LcJsonFormatDate
    public Date loanEndDate;
    @LcJsonFormatDate
    public Date loanStartDate;
    @LcJsonFormatDate
    public Date reminderDate;

    @Override
    @JsonIgnore
    @BsonIgnore
    public DurableItemsOnLoanRef getRef() {
        DurableItemsOnLoanRef ref = new DurableItemsOnLoanRef();
        ref.id = this.getId();

        return ref;
    }
}