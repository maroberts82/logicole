export class InvReturnCheckInfo {
  public checkFrom?: string;
  public checkDate?: string;
  public amount?: number;
  public checkNumber?: string;
  public comments?: string;

  constructor(obj?: InvReturnCheckInfo) {
    this.checkFrom = obj && obj.checkFrom || '';
    this.checkDate = obj && obj.checkDate || '';
    this.amount = obj && obj.amount || 0;
    this.checkNumber = obj && obj.checkNumber || '';
    this.comments = obj && obj.comments || '';
  }
}
