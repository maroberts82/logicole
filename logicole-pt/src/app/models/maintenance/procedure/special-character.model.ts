export class SpecialCharacter {
  public id: string;
  public symbol: string;
  public description: string;
  public unicodeCodePoint: string;

  constructor(obj?: SpecialCharacter) {
    this.id = obj && obj.id;
    this.symbol = obj && obj.symbol;
    this.description = obj && obj.description;
    this.unicodeCodePoint = obj && obj.unicodeCodePoint;
  }
}
