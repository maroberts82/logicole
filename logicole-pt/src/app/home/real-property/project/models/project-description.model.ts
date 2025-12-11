export class ProjectDescription {
  public id: string;
  public description: string;

  constructor(obj?: ProjectDescription) {
    this.id = obj && obj.id || '';
    this.description = obj && obj.description || '';
  }
}
