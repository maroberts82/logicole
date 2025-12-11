export class InvReturnDestructionInfo {
  public method?: string;
  public destructDate?: string;
  public cost?: number;
  public status?: string;
  public comments?: string;

  constructor(obj?: InvReturnDestructionInfo) {
    this.method = obj && obj.method || '';
    this.destructDate = obj && obj.destructDate || '';
    this.cost = obj && obj.cost || 0;
    this.status = obj && obj.status || '';
    this.comments = obj && obj.comments || '';
  }
}
