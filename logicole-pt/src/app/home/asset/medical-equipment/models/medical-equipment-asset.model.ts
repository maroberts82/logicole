import {MedicalEquipmentGeneralInformation} from './medical-equipment-general-information.model';
import {MedicalEquipmentSystem} from './medical-equipment-system.model';
import {MESoftware} from './me-software.model';
import {MedicalEquipmentLiterature} from './medical-equipment-literature.model';
import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentAssetLoanRef} from './medical-equipment-asset-loan-ref.model';
import {CustodianRef} from '../../custodian/models/custodian-ref.model';


export class MedicalEquipmentAsset {
  public equipmentSoftware: MESoftware[] = [];
  public custodianRef: CustodianRef;
  public subCustodianRef: CustodianRef;
  public generalInformation: MedicalEquipmentGeneralInformation;
  public literature: MedicalEquipmentLiterature[] = [];
  public system: MedicalEquipmentSystem;
  public errorRecord: boolean = false;
  public itemId: string = '';
  public customerRef: OrganizationRef = new OrganizationRef();
  public equipmentLoanRef: MedicalEquipmentAssetLoanRef = new MedicalEquipmentAssetLoanRef();
}
