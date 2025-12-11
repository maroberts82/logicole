import {PurchaseCardRef} from './purchase-card-ref.model';
import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {ReconciliationHistory} from './reconciliation-history.model';

export class ReconciliationPeriod {
  public id: string;
  public startDate: Date;
  public endDate: Date;
  public voidedDate: Date;
  public reconciledDate: Date;
  public statementTotal: number;
  public paymentTotal: number;
  public purchaseCardRef: PurchaseCardRef;
  public userProfileRef: UserProfileRef;
  public reconciliationHistories: ReconciliationHistory[] = [];

  constructor(obj?: ReconciliationPeriod) {
    this.id = obj && obj.id;
    this.startDate = obj && obj.startDate;
    this.endDate = obj && obj.endDate;
    this.voidedDate = obj && obj.voidedDate;
    this.reconciledDate = obj && obj.reconciledDate;
    this.statementTotal = obj && obj.statementTotal;
    this.paymentTotal = obj && obj.paymentTotal;
    this.purchaseCardRef = obj && obj.purchaseCardRef;
    this.userProfileRef = obj && obj.userProfileRef;
    this.reconciliationHistories = obj && obj.reconciliationHistories;
  }
}
