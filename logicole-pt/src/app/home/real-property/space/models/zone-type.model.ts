export class ZoneType {
  public id: string;
  public name: string;
  public description: string;

  constructor(obj?: ZoneType) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
  }
}
