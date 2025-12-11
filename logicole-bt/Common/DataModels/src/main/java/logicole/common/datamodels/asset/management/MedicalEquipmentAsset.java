package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.organization.OrganizationRef;

public class MedicalEquipmentAsset {
    public CustodianRef custodianRef;
    public CustodianRef subCustodianRef;
    public MedicalEquipmentGeneralInformation generalInformation;
    public MedicalEquipmentLocation location;
    public MedicalEquipmentSystem system;
    public OrganizationRef customerRef;
}
