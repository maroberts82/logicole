export class ProjectTypeRef {
  public id: string;
  public type: string;
  public hashValue: number;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.type = obj && obj.type || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
