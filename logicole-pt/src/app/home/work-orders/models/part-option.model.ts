export class PartOption {
  public partNumber: string;
  public partDescription: string;

  constructor(obj?: PartOption) {
    this.partNumber = obj && obj.partNumber;
    this.partDescription = obj && obj.partDescription;
  }
}
