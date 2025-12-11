export class FacCodeRef {
  public id: string;
  public code: string;
  public name: string;

  constructor(obj?: FacCodeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.name = obj && obj.name || null;
  }
}
