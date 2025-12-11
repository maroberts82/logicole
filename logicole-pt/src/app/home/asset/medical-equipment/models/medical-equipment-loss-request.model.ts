import {TransactionReasonRef} from './transaction-reason-ref.model';
import {SalesCodeType} from '../../../finance/models/sales-code-type.model';

export class MedicalEquipmentLossRequest {
  public ids: Array<string> = [];
  public transactionReasonRef: TransactionReasonRef = new TransactionReasonRef();
  public formNumber: string|null = null;
  public isTransportationRequired: boolean|null = null;
  public receivingAgency: SalesCodeType = new SalesCodeType();
  public remarks: string|null = null;
  public routingIdentifierCode: string|null = null;
  public dodaacOrganizationName: string|null = null;

  constructor(obj?: Partial<MedicalEquipmentLossRequest>) {
    if (obj) {
      this.ids = obj.hasOwnProperty('ids') ? obj.ids : new MedicalEquipmentLossRequest().ids;
      this.transactionReasonRef = obj.hasOwnProperty('transactionReasonRef') ? obj.transactionReasonRef : new MedicalEquipmentLossRequest().transactionReasonRef;
      this.formNumber = obj.hasOwnProperty('formNumber') ? obj.formNumber : new MedicalEquipmentLossRequest().formNumber;
      this.isTransportationRequired = obj.hasOwnProperty('isTransportationRequired') ? obj.isTransportationRequired : new MedicalEquipmentLossRequest().isTransportationRequired;
      this.receivingAgency = obj.hasOwnProperty('receivingAgency') ? obj.receivingAgency : new MedicalEquipmentLossRequest().receivingAgency;
      this.remarks = obj.hasOwnProperty('remarks') ? obj.remarks : new MedicalEquipmentLossRequest().remarks;
      this.routingIdentifierCode = obj.hasOwnProperty('routingIdentifierCode') ? obj.routingIdentifierCode : new MedicalEquipmentLossRequest().routingIdentifierCode;
      this.dodaacOrganizationName = obj.hasOwnProperty('dodaacOrganizationName') ? obj.dodaacOrganizationName : new MedicalEquipmentLossRequest().dodaacOrganizationName;
    }
  }

}
