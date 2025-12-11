package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicalEquipmentItemsOnLoan extends PersistedEntity implements IReferencedData {
    public Boolean isRenewed;

    public String identifier;
    public String loanByName;

    public AssetRef assetRef;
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
    public MedicalEquipmentItemsOnLoanRef getRef() {
        MedicalEquipmentItemsOnLoanRef ref = new MedicalEquipmentItemsOnLoanRef();
        ref.id = this.getId();

        return ref;
    }
}