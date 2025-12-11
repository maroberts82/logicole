export class SignalCode {
  public id?: string;
  public code: string;
  public description: string;

  // PT only
  public displayText: string;

  constructor(obj: SignalCode) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
  }
}
