export class LandArea {
  public value: number;
  public uomCode: string;

  constructor(obj?: LandArea) {
    this.value = obj && obj.value || 0;
    this.uomCode = obj && obj.uomCode || '';
  }
}
