import { FundingNodeRef } from 'app/home/finance/models/funding-node-ref.model';
import { PurchaseCardRef } from 'app/home/finance/models/purchase-card-ref.model';
import { DemandCodeRef } from 'app/home/order/cart/models/demand-code-ref.model';

export class OrderBusinessEvent {
  public createdDate: Date;
  public documentNumber: string;
  public leadDocumentNumber: string;
  public externalDocumentNumber: string;
  public financeDocumentNumber: string;
  public customerItemIdentifier: string;
  public customerIdentifier: string;
  public longItemDescription: string;
  public quantity: number;
  public packageUnit: string;
  public price: number;
  public sellerName: string;
  public sellerType: string;
  public callNumber: string;
  public ecatCallNumber: string;
  public contractNumber: string;
  public fundCode: string;
  public refundCode: string;
  public demandCodeRef: DemandCodeRef;
  public shipmentStatusCode: string;
  public enterpriseProductIdentifier: string;
  public fundingNodeRef: FundingNodeRef;
  public purchaseCardRef: PurchaseCardRef;
  public stratificationType: string;
  public stratificationState: string;
  public legacyTransactionCode: string;
  public mmacCode: string;

  constructor(obj?: OrderBusinessEvent) {
    this.demandCodeRef = obj && obj.demandCodeRef || null;
    this.fundingNodeRef = obj && obj.fundingNodeRef || new FundingNodeRef();
    this.purchaseCardRef = obj && obj.purchaseCardRef || new PurchaseCardRef();
    this.createdDate = obj && obj.createdDate || null;
    this.documentNumber = obj && obj.documentNumber || '';
    this.leadDocumentNumber = obj && obj.leadDocumentNumber || '';
    this.externalDocumentNumber = obj && obj.externalDocumentNumber || '';
    this.financeDocumentNumber = obj && obj.financeDocumentNumber || '';
    this.customerItemIdentifier = obj && obj.customerItemIdentifier || '';
    this.customerIdentifier = obj && obj.customerIdentifier || '';
    this.longItemDescription = obj && obj.longItemDescription || '';
    this.packageUnit = obj && obj.packageUnit || '';
    this.sellerName = obj && obj.sellerName || '';
    this.sellerType = obj && obj.sellerType || '';
    this.callNumber = obj && obj.callNumber || '';
    this.ecatCallNumber = obj && obj.ecatCallNumber || '';
    this.contractNumber = obj && obj.contractNumber || '';
    this.fundCode = obj && obj.fundCode || '';
    this.refundCode = obj && obj.refundCode || '';
    this.shipmentStatusCode = obj && obj.shipmentStatusCode || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.stratificationType = obj && obj.stratificationType || '';
    this.stratificationState = obj && obj.stratificationState || '';
    this.legacyTransactionCode = obj && obj.legacyTransactionCode || '';
    this.quantity = obj && obj.quantity;
    this.price = obj && obj.price;
    this.mmacCode = obj && obj.mmacCode || '';
  }
}
