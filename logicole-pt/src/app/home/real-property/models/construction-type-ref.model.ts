export class ConstructionTypeRef {
  public id: string;
  public code: string;
  public name: string;
  public title: string;
  public hashValue: number;

  constructor(obj?: ConstructionTypeRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
    this.title = obj && obj.title || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
