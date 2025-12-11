export class BulkAction {
  public actionType: string;
  public menuText: string;
  public description: string;

  constructor(obj?: any) {
    this.actionType = obj && obj.actionType || '';
    this.menuText = obj && obj.menuText || '';
    this.description = obj && obj.description || null;
  }
}
