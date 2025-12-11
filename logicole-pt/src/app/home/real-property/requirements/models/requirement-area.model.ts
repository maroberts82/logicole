export class RequirementArea {
  public id: string;
  public requirementArea: number;
  public requirementAreaUom: string;
  public substandardArea: number;
  public substandardAreaUom: string;
  public adequateArea: number;
  public adequateAreaUom: string;

  constructor(obj?: RequirementArea) {
    this.id = obj && obj.id || '';
    this.requirementArea = obj && obj.requirementArea || null;
    this.requirementAreaUom = obj && obj.requirementAreaUom || '';
    this.substandardArea = obj && obj.substandardArea || null;
    this.substandardAreaUom = obj && obj.substandardAreaUom || '';
    this.adequateArea = obj && obj.adequateArea || null;
    this.adequateAreaUom = obj && obj.adequateAreaUom || '';
  }
}
