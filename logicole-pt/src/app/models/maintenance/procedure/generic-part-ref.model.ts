export class GenericPartRef {
  public id: string;
  public number: string;
  public description: string;
  public manufacturer: string;

  constructor(obj?: GenericPartRef) {
    this.id = obj && obj.id;
    this.number = obj && obj.number;
    this.description = obj && obj.description;
    this.manufacturer = obj && obj.manufacturer;
  }
}
