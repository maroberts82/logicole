
export class MinimumEssentialCharacteristicsRef {
  public id: string;
  public jsn: string;
  public nomenclature: string;
  public description: string;

  constructor(obj?: MinimumEssentialCharacteristicsRef) {
    this.id = obj && obj.id;
    this.jsn = obj && obj.jsn;
    this.nomenclature = obj && obj.nomenclature;
    this.description = obj && obj.description;
  }
}
