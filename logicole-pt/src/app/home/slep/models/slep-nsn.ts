export class SlepNsn {
  public nsn: string;
  public searchNsn: string;
  public nomenclature: string;
  public unitOfIssueCode: string;
  public unitOfIssueQty: number;
  public unitPrice: number;
  public nsnStatus: string;
  public comment: string;
  public updatedDate: string;
  public updatedBy: string;

  constructor(obj?: SlepNsn) {
    this.nsn = obj && obj.nsn || null;
    this.searchNsn = obj && obj.searchNsn || null;
    this.nomenclature = obj && obj.nomenclature || null;
    this.unitOfIssueCode = obj && obj.unitOfIssueCode || null;
    this.unitOfIssueQty = obj && obj.unitOfIssueQty || null;
    this.unitPrice = obj && obj.unitPrice || null;
    this.nsnStatus = obj && obj.nsnStatus || null;
    this.comment = obj && obj.comment || null;
    this.updatedDate = obj && obj.updatedDate || null;
    this.updatedBy = obj && obj.updatedBy || null;
  }


}
