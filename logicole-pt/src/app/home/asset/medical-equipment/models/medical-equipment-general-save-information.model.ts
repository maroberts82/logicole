import {MedicalEquipmentGeneralInformation} from './medical-equipment-general-information.model';
import {MedicalEquipmentSystem} from './medical-equipment-system.model';
import {AssetAcquisitionInformation} from '../../asset-management/models/asset-acquisition-information.model';

export class MEGeneralSaveInformation {
  public commodityType: string = '';
  public lifeExpectancyYearsQty: number = 0;
  public acquisitionInformation: AssetAcquisitionInformation = new AssetAcquisitionInformation();
  public generalInformation: MedicalEquipmentGeneralInformation = new  MedicalEquipmentGeneralInformation();
  public system: MedicalEquipmentSystem = new MedicalEquipmentSystem();


}
