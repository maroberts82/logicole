export class MediaStatusCodeRef {
  public id?: string;
  public code: string;
  public description: string;

  constructor(obj?: MediaStatusCodeRef) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
  }
}
