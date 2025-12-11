import {DiscrepancyDistribution} from './discrepancy-distribution.model';

export class Discrepancy {
  public id: string;
  public status: string;
  public isRodOnly: boolean;
  public atFault: string;
  public isConsequential: boolean;
  public dueInQuantity: number;
  public billedQuantity: number;
  public shippedQuantity: number;
  public discrepancyQuantity: number;
  public reason: string;
  public actionCode: string;  /* BT: EDiscrepancyActionCode */
  public discrepancyCode: string; /* BT: EDiscrepancyCode */
  public invoiceNumber: string;
  public invoiceDate: Date;
  public createdBy: string;
  public createdDate: Date;
  public distributionDetail: Array<DiscrepancyDistribution>;

  // UI only
  public isNewRecord: boolean = false;
  public idForRemoval: number; /* User clicks cancel - decides not to create new one */

  constructor(obj?: Discrepancy) {
    this.id = obj && obj.id || '';
    this.status = obj && obj.status || '';
    this.isRodOnly = obj && obj.isRodOnly || false;
    this.atFault = obj && obj.atFault || null;
    this.isConsequential = obj && obj.isConsequential || false;
    this.dueInQuantity = obj && obj.dueInQuantity || 0;
    this.billedQuantity = obj && obj.billedQuantity || 0;
    this.shippedQuantity = obj && obj.shippedQuantity || 0;
    // this.receiptDocQuantity = obj && obj.receiptDocQuantity || 0;
    // this.receivedQuantity = obj && obj.receivedQuantity || 0;
    this.discrepancyQuantity = obj && obj.discrepancyQuantity || 0;
    this.reason = obj && obj.reason || '';
    this.actionCode = obj && obj.actionCode || null;
    this.discrepancyCode = obj && obj.discrepancyCode || null;
    this.invoiceNumber = obj && obj.invoiceNumber || '';
    this.invoiceDate = obj && obj.invoiceDate || null;
    this.createdBy = obj && obj.createdBy || '';
    this.createdDate = obj && obj.createdDate || null;
    this.distributionDetail = obj && obj.distributionDetail || [];
  }
}
