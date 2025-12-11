export class ToolMaterial {
  public description: string;
  public isMarkedForDelete: boolean = false;
  public isNew: boolean = false;

  constructor(obj?: any) {
    this.description = obj && obj.description;
  }
}
