import {PurchasingStatusDTO} from './purchasing-status-dto.model';

export class PurchasingStatus {
  public user: string;
  public statusDescription: string;
  public commercialAndGovernmentEntityCode: string;
  public dataUniversalNumberingSystemNumber: string;
  public purchasingStatusDTO: PurchasingStatusDTO;

  constructor(obj?: PurchasingStatus) {
    this.user = obj && obj.user || null;
    this.statusDescription = obj && obj.statusDescription || null;
    this.commercialAndGovernmentEntityCode = obj && obj.commercialAndGovernmentEntityCode || null;
    this.dataUniversalNumberingSystemNumber = obj && obj.dataUniversalNumberingSystemNumber || null;
    this.purchasingStatusDTO = obj && obj.purchasingStatusDTO || null;
  }

}
