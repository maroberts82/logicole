export class CommingledRef {

  public id: string = '';
  public commingledCode: string = '';

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.commingledCode = obj && obj.commingledCode || '';
  }
}
