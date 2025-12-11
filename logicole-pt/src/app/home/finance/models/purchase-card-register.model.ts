import {OrderRef} from '../../order/models/order-ref.model';
import {SellerRef} from '../../fulfillment/models/seller-ref.model';
import {BuyerAuthorizedSupplier} from '@lc-buyer-models';
import {ReconciliationPeriodRef} from './reconciliation-period-ref.model';

export class PurchaseCardRegister {
  public id: string;
  public orderRef: OrderRef;
  public sellerRef: SellerRef;
  public supplierRef: BuyerAuthorizedSupplier;
  public reconciliationState: string;
  public callNumber: string;
  public purchaseType: string;
  public reconciledDate: Date;
  public contractNumber: string;
  public dfasTxDate: Date;
  public reconciledTotal: number;
  public outstandingTotal: number;
  public orderAdjustment: number;
  public orderDate: Date;

  public orderStatus: string;
  public currentStatement: number;
  public reconciliationPeriodRefs: ReconciliationPeriodRef[];

  constructor(obj?: PurchaseCardRegister) {
    this.id = obj && obj.id;
    this.orderRef = obj && obj.orderRef || new OrderRef();
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    this.supplierRef = obj && obj.supplierRef || new BuyerAuthorizedSupplier();
    this.reconciliationState = obj && obj.reconciliationState;
    this.callNumber = obj && obj.callNumber;
    this.purchaseType = obj && obj.purchaseType;
    this.reconciledDate = obj && obj.reconciledDate;
    this.contractNumber = obj && obj.contractNumber;
    this.dfasTxDate = obj && obj.dfasTxDate;
    this.reconciledTotal = obj && obj.reconciledTotal;
    this.outstandingTotal = obj && obj.outstandingTotal;
    this.orderAdjustment = obj && obj.orderAdjustment;
    this.orderDate = obj && obj.orderDate;

    this.orderStatus = obj && obj.orderStatus;
    this.currentStatement = obj && obj.currentStatement;
    this.reconciliationPeriodRefs = obj && obj.reconciliationPeriodRefs;
  }
}
