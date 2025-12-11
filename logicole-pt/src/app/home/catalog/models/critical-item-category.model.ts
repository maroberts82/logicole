export class CriticalItemCategory {
  public id: string;
  public category: string;
  public subCategory: string;


  constructor(obj?: CriticalItemCategory) {
    this.id = obj && obj.id;
    this.category = obj && obj.category;
    this.subCategory = obj && obj.subCategory;
  }
}
