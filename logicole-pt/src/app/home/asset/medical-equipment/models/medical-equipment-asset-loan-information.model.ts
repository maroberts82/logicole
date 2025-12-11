import {MedicalEquipmentAssetLoanRef} from './medical-equipment-asset-loan-ref.model';
import {EquipmentItemsLoanInformation} from './equipment-items-loan-information.model';
import {DurableItemsLoanInformation} from './durable-items-loan-information.model';

export class MedicalEquipmentAssetLoanInformation {
  public durableItemsLoanInformation: DurableItemsLoanInformation = new DurableItemsLoanInformation();
  public equipmentItemsLoanInformation: EquipmentItemsLoanInformation = new EquipmentItemsLoanInformation();

  public equipmentLoanRef: MedicalEquipmentAssetLoanRef = new MedicalEquipmentAssetLoanRef();
}
