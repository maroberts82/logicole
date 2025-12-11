package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicalEquipmentAssetLoanSearchResults {
    public Boolean isActive;

    public String id;
    public String loanIdentifier;

    public MedicalEquipmentLoanToInformation loanToInformation;
    public OrganizationRef managedByNodeRef;
}
