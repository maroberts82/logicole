

export class Duration {
  public name: string;
  public years: number;
  public isDefault: boolean;

  constructor(obj?: any) {
    this.name = obj && obj.name;
    this.years = obj && obj.years;
    this.isDefault = obj && obj.isDefault;
  }
}
