export class Accountability {
  public id: string = '';
  public accountabilityCode: string = '';
  public accountabilityDescription: string = '';

  constructor(obj?: Partial<Accountability>) {
    this.id = obj?.id ?? '';
    this.accountabilityCode = obj?.accountabilityCode ?? '';
    this.accountabilityDescription = obj?.accountabilityDescription ?? '';
  }
}
