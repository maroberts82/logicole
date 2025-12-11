export class InstrumentAmendment {
  public amendmentNumber: string;
  public amendmentDate: Date;
  public amendmentReasonTx: string;
  public amendmentNoteTx: string;

  // PT Field
  public isMarkedForDelete: boolean = false;

  constructor(obj?: InstrumentAmendment) {
    this.amendmentNumber = obj && obj.amendmentNumber || '';
    this.amendmentDate = obj && obj.amendmentDate || null;
    this.amendmentReasonTx = obj && obj.amendmentReasonTx || '';
    this.amendmentNoteTx = obj && obj.amendmentNoteTx || '';
  }
}
