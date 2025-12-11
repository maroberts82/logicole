export class InvLocationTypeRef {
  public id: string;
  public name: string;

  constructor(obj?: any);
  constructor(obj: InvLocationTypeRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
  }
}
