export class EquipmentReportingCodeRef {

  public id: string = '';
  public code: string;
  public text: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.text = obj && obj.text || '';
  }
}
