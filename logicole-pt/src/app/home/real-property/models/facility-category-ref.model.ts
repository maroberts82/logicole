export class FacilityCategoryRef {
  public id: string;
  public name: string;

  constructor(obj?: FacilityCategoryRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
  }
}
