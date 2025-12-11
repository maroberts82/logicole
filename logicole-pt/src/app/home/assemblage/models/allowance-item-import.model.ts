export class AllowanceItemImport{
  public id: string = '';
  public serialReference: string;
  public itemId: string;
  public minimumQuantityAllowance: string;
  public criticalCode: string;
  public criticalQuantity: string;
  public fileName: string;
  public uploadedBy: string;
  public processingStatus: string;
  public errors: string[] = [];
  public notifications: string[] = [];

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.serialReference = obj && obj.serialReference || '';
    this.itemId = obj && obj.itemId || '';
    this.minimumQuantityAllowance = obj && obj.minimumQuantityAllowance || '';
    this.criticalCode = obj && obj.criticalCode || '';
    this.criticalQuantity = obj && obj.criticalQuantity || '';
    this.uploadedBy = obj && obj.uploadedBy || '';
    this.fileName = obj && obj.fileName || '';
    this.processingStatus = obj && obj.processingStatus || '';

    if (obj && obj.errors) {
      this.errors = [];
      for (let i = 0; i < obj.errors.length; i++) {
        this.errors.push(obj.errors[i]);
      }
    } else {
      this.errors = [];
    }

    if (obj && obj.notifications) {
      this.notifications = [];
      for (let i = 0; i < obj.notifications.length; i++) {
        this.notifications.push(obj.notifications[i]);
      }
    } else {
      this.notifications = [];
    }
  }
}
