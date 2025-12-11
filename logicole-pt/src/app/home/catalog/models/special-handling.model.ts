export class SpecialHandling {
  public code: string;
  public description: string;
  public dangerousGoodClassNum: number;
  public dangerousGoodSubClassNum: number;
  public id: string;

  constructor(obj?: SpecialHandling) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.dangerousGoodClassNum = obj && obj.dangerousGoodClassNum;
    this.dangerousGoodSubClassNum = obj && obj.dangerousGoodSubClassNum;
  }
}
