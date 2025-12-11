
export class ItemTaskRequestDetail {
  public entryDate: Date;
  public category: string;
  public requestId: string;
  public detailLevel: string;
  public message: string;
  public userPkiDn: string;
  public exceptionText: string;


  constructor(obj?: ItemTaskRequestDetail) {
    this.entryDate = obj && obj.entryDate;
    this.category = obj && obj.category;
    this.requestId = obj && obj.requestId;
    this.detailLevel = obj && obj.detailLevel
    this.message = obj && obj.message;
    this.userPkiDn = obj && obj.userPkiDn;
    this.exceptionText = obj && obj.exceptionText

  }
}
