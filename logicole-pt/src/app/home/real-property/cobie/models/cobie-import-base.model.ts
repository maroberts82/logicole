export class COBieImportBase {
  public cobieFileImportId: string = '';
  public createUserEmail: string = '';
  public createdDate: Date = null;
  public externalSystemName: string = '';
  public externalObjectTypeCode: string = '';
  public externalObjectId: string = '';
  public selectIndicator: boolean = false;
  public statusCode: string = '';
  public processErrorMessage: string = '';

  constructor(obj?: COBieImportBase) {
    this.cobieFileImportId = obj && obj.cobieFileImportId || '';
    this.createUserEmail = obj && obj.createUserEmail || '';
    this.createdDate = obj && obj.createdDate || null;
    this.externalSystemName = obj && obj.externalSystemName || '';
    this.externalObjectTypeCode = obj && obj.externalObjectTypeCode || '';
    this.externalObjectId = obj && obj.externalObjectId || '';
    this.selectIndicator = obj && obj.selectIndicator || false;
    this.statusCode = obj && obj.statusCode || '';
    this.processErrorMessage = obj && obj.processErrorMessage || '';
  }
}
