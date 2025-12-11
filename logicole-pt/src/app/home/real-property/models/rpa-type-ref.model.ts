export class RpaTypeRef {
  public id: string;
  public code: string;
  public title: string;
  public hashValue: number;

  constructor(obj?: RpaTypeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.title = obj && obj.title || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
