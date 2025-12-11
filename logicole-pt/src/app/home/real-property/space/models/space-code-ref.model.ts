export class SpaceCodeRef {
  public id: string;
  public code: string;
  public description: string;
  public hashValue: number;

  constructor(obj?: SpaceCodeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
