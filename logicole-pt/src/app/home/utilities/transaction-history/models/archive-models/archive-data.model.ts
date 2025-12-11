export class ArchiveData {

  public bsmTransDate: Date;
  public callNumber: string;
  public contractLineItemNumber: string;
  public contractNumber: string;
  public dfasBlockNumber: string;
  public dfasDocumentNumber: string;
  public documentNumber: string;
  public dodaac: string;
  public ecatCallNumber: string;
  public fiscalYear: number;
  public fundCenter: string;
  public fundCode: string;
  public itemDescription: string;
  public itemId: string;
  public quantity: number;
  public refundCode: string;
  public reverseTransaction: string;
  public reversedQuantity: number;
  public sloa: string;
  public sourceOfSupplyCode: string;
  public sourceOfSupplyTypeCode: string;
  public stratStateCode: string;
  public stratTypeCode: string;
  public supplierName: string;
  public total: number;
  public transactionCode: string;
  public unitOfPurchaseCode: string;
  public unitOfPurchasePrice: number;
  public userId: string;
  public linked_duein: string;

  public occurredDate: Date;

  constructor(obj?: ArchiveData) {
    this.bsmTransDate = obj && obj.bsmTransDate || null;
    this.callNumber = obj && obj.callNumber || '';
    this.contractLineItemNumber = obj && obj.contractLineItemNumber || '';
    this.contractNumber = obj && obj.contractNumber || '';
    this.dfasBlockNumber = obj && obj.dfasBlockNumber || '';
    this.dfasDocumentNumber = obj && obj.dfasDocumentNumber || '';
    this.documentNumber = obj && obj.documentNumber || '';
    this.dodaac = obj && obj.dodaac || '';
    this.ecatCallNumber = obj && obj.ecatCallNumber || '';
    this.fiscalYear = obj && obj.fiscalYear || 0;
    this.fundCenter = obj && obj.fundCenter || '';
    this.fundCode = obj && obj.fundCode || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.itemId = obj && obj.itemId || '';
    this.quantity = obj && obj.quantity || 0;
    this.refundCode = obj && obj.refundCode || '';
    this.reverseTransaction = obj && obj.reverseTransaction || '';
    this.reversedQuantity = obj && obj.reversedQuantity || 0;
    this.sloa = obj && obj.sloa || '';
    this.sourceOfSupplyCode = obj && obj.sourceOfSupplyCode || '';
    this.sourceOfSupplyTypeCode = obj && obj.sourceOfSupplyTypeCode || '';
    this.stratStateCode = obj && obj.stratStateCode || '';
    this.stratTypeCode = obj && obj.stratTypeCode || '';
    this.supplierName = obj && obj.supplierName || '';
    this.total = obj && obj.total || 0;
    this.transactionCode = obj && obj.transactionCode || '';
    this.unitOfPurchaseCode = obj && obj.unitOfPurchaseCode || '';
    this.unitOfPurchasePrice = obj && obj.unitOfPurchasePrice || 0.00;
    this.userId = obj && obj.userId || '';
    this.linked_duein = obj && obj.linked_duein || '';
    this.occurredDate = obj && obj.occurredDate || null;
  }

}
