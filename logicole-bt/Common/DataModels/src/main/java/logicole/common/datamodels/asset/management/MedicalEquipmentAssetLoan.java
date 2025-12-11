package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicalEquipmentAssetLoan extends PersistedEntity implements IReferencedData {
    public Boolean isActive;
    public String loanIdentifier;
    public List<Note> notes = new ArrayList<>();
    public MedicalEquipmentLoanFromInformation loanFromInformation;
    public MedicalEquipmentLoanToInformation loanToInformation;
    public OrganizationRef managedByNodeRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public MedicalEquipmentAssetLoanRef getRef() {
        MedicalEquipmentAssetLoanRef ref = new MedicalEquipmentAssetLoanRef();
        ref.id = this.getId();
        ref.isActive = this.isActive;
        ref.loanIdentifier = this.loanIdentifier;
        ref.loanFromInformation = this.loanFromInformation;

        return ref;
    }
}