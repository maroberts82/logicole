export class ConstructionMaterialRef {
  public id: string;
  public code: string;
  public title: string;
  public description: string;
  public hashValue: number;

  constructor(obj?: ConstructionMaterialRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.title = obj && obj.title || '';
    this.description = obj && obj.description || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
