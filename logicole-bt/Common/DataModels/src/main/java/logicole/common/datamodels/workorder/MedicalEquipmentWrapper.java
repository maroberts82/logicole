package logicole.common.datamodels.workorder;


import logicole.common.datamodels.asset.management.CustodianRef;
import logicole.common.datamodels.asset.management.MedicalEquipmentGeneralInformation;
import logicole.common.datamodels.asset.management.MedicalEquipmentLocation;
import logicole.common.datamodels.maintenance.technician.TechnicianRef;
import logicole.common.datamodels.organization.OrganizationRef;

// TODO

/**
 * Used to house the ME Asset related data needed in a ME Work Order. We may need a List of these at some point
 * if a ME Work Order contains sub-component assets
 **/
public class MedicalEquipmentWrapper {
    public OrganizationRef customerRef;
    public MedicalEquipmentGeneralInformation generalInformation = new MedicalEquipmentGeneralInformation();
    public MedicalEquipmentLocation location = new MedicalEquipmentLocation();
    public CustodianRef custodianRef = new CustodianRef();
    public CustodianRef subCustodianRef = new CustodianRef();
    public String enterpriseProductIdentifier;
    public String deviceClass;
    public String commonModel;
    public String risk;
    public Boolean isLifeSupport;
    public String veteransAffairsIdentifier;
    public TechnicianRef technicianRef = new TechnicianRef();
}
