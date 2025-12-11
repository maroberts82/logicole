export class ProjectRef {
  public id: string;
  public projectNumber: string;
  public title: string;
  public siteDodaac: string;
  public hashValue: number;

  constructor(obj?: ProjectRef) {
    this.id = obj && obj.id || null;
    this.projectNumber = obj && obj.projectNumber || null;
    this.title = obj && obj.title || null;
    this.siteDodaac = obj && obj.siteDodaac || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
