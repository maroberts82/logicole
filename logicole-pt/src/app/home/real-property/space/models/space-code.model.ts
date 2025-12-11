export class SpaceCode {
  public code: string;
  public description: string;

  constructor(obj?: SpaceCode) {
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
  }
}
