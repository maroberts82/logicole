export class PaintTypeRef {
  public id: string;
  public type: string;

  constructor(obj?: PaintTypeRef) {
    this.id = obj && obj.id || null;
    this.type = obj && obj.type || '';
  }
}
