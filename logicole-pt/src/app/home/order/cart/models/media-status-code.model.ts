export class MediaStatusCode {
  public id?: string;
  public code: string;
  public description: string;

  // PT only
  public displayText: string;

  constructor(obj: MediaStatusCode) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
  }
}
