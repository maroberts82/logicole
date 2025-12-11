export class InvRestriction {
  public name: string;

  constructor(obj?: any);
  constructor(obj: InvRestriction) {
    this.name = obj && obj.name || null;
  }
}
