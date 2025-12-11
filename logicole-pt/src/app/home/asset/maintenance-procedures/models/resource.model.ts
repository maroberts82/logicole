export class Resource {
  public id: string;
  public name: string;
  public description: string;
  public isMarkedForDelete: boolean = false;
  public isMarkedForEdit: boolean = false;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.description = obj && obj.description;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.isMarkedForEdit = obj && obj.isMarkedForEdit || false;
  }
}
