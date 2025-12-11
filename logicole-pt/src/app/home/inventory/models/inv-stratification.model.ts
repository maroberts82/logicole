export class InvStratification {
  public id: string;
  public name: string;

  constructor(obj?: any);
  constructor(obj: InvStratification) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
  }
}
