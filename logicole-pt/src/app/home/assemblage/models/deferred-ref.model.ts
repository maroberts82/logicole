export class DeferredRef {

  public id: string = '';
  public deferredCode: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.deferredCode = obj && obj.deferredCode || '';
  }
}
