export class InvDestructionMethod {
  public id: string;
  public name: string;
  public isActive: boolean;

  constructor(obj?: any);
  constructor(obj: InvDestructionMethod) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.isActive = obj && obj.isActive || false;
  }
}
