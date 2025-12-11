import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentGeneralInformation} from '../../../asset/medical-equipment/models/medical-equipment-general-information.model';
import {MedicalEquipmentLocation} from '../../../asset/medical-equipment/models/medical-equipment-location.model';
import {CustodianRef} from '../../../asset/custodian/models/custodian-ref.model';
import {TechnicianRef} from '@lc-maintenance-technician-models';

export class MedicalEquipmentWrapper {
  public customerRef: OrganizationRef;
  public generalInformation: MedicalEquipmentGeneralInformation;
  public location: MedicalEquipmentLocation;
  public custodianRef: CustodianRef;
  public subCustodianRef: CustodianRef;
  public enterpriseProductIdentifier: string;
  public commonModel: string;
  public risk: string;
  public isLifeSupport: boolean;
  public veteransAffairsIdentifier: string;
  public technicianRef: TechnicianRef;

  constructor(obj?: MedicalEquipmentWrapper) {
    this.customerRef = obj && obj.customerRef;
    this.generalInformation = obj && obj.generalInformation;
    this.location = obj && obj.location || new MedicalEquipmentLocation();
    this.custodianRef = obj && obj.custodianRef || new CustodianRef();
    this.subCustodianRef = obj && obj.subCustodianRef || new CustodianRef();
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier;
    this.commonModel = obj && obj.commonModel;
    this.risk = obj && obj.risk;
    this.isLifeSupport = obj && obj.isLifeSupport;
    this.veteransAffairsIdentifier = obj && obj.veteransAffairsIdentifier;
    this.technicianRef = obj && obj.technicianRef || new TechnicianRef();
  }
}
