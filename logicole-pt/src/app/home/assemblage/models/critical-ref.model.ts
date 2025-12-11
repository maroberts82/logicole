export class CriticalRef {

  public id: string = '';
  public criticalCode: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.criticalCode = obj && obj.criticalCode || '';
  }
}
