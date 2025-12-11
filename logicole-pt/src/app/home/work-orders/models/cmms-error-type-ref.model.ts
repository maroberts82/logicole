export class CmmsErrorTypeRef {
  public errorType: string;
  public description: string;
  public actionFailed: boolean;

    constructor(obj?: any) {
    this.errorType = obj && obj.errorType || null;
    this.description = obj && obj.description || null;
    this.actionFailed = obj && obj.actionFailed || false;
  }
}
