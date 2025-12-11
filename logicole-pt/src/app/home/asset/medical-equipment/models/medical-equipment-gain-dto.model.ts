import {Asset} from '../../asset-management/models/asset.model';

export class MedicalEquipmentGainDTO {
  public transactionReasonId: string;
  public remarks: string;
  public assetList: Asset[] = [];
}
