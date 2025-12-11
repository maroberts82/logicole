export class CriticalItemCategoryRef {
  public id: string;
  public name: string;

  constructor(obj?: CriticalItemCategoryRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
  }
}
