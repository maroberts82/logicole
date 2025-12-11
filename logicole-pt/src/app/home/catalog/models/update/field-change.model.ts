export class FieldChange {
  public id: string;
  public fieldName: string;
  public fieldType: string;
  public initialValue: string;
  public updatedValue: string;


  constructor(obj: FieldChange){
    this.id = obj && obj.id || '';
    this.fieldName = obj && obj.fieldName || '';
    this.fieldType = obj && obj.fieldType || '';
    this.initialValue = obj && obj.initialValue || '';
    this.updatedValue = obj && obj.updatedValue || '';
  }
}
