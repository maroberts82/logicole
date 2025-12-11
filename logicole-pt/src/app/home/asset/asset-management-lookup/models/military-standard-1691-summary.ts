
export class MilitaryStandard1691Summary {
  public id: string;
  public jsn: string;
  public description: string;
  public nomenclature: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.jsn = obj && obj.jsn;
    this.description = obj && obj.description;
    this.nomenclature = obj && obj.nomenclature;
  }
}
