import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {ReconciliationPeriodRef} from './reconciliation-period-ref.model';
import {PurchaseCardRegisterRef} from './purchase-card-register-ref.model';

export class ReconciliationHistory {
  public id: string;
  public reconciliationAction: string;
  public bankStatementDate: Date;
  public bankStatementAmount: number;
  public occurredDate: Date;
  public byUser: UserProfileRef;
  public voidedDate: Date;
  public voidedByUser: UserProfileRef;
  public purchaseCardRegisterRef: PurchaseCardRegisterRef;
  public reconciliationPeriodRef: ReconciliationPeriodRef;

  // PT Only
  public isMarkedForVoiding: boolean = false;

  constructor(obj?: ReconciliationHistory) {
    this.id = obj && obj.id;
    this.reconciliationAction = obj && obj.reconciliationAction;
    this.voidedDate = obj && obj.voidedDate;
    this.bankStatementDate = obj && obj.bankStatementDate;
    this.bankStatementAmount = obj && obj.bankStatementAmount;
    this.occurredDate = obj && obj.occurredDate;
    this.byUser = obj && obj.byUser;
    this.voidedDate = obj && obj.voidedDate;
    this.voidedByUser = obj && obj.voidedByUser;
    this.purchaseCardRegisterRef = obj && obj.purchaseCardRegisterRef;
    this.reconciliationPeriodRef = obj && obj.reconciliationPeriodRef;
  }
}
