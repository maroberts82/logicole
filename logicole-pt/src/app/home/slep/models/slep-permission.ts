export class SlepPermission {
  public comment: string;
  public service: string;
  public dodaacIds: Array<string>;

  constructor(obj?: SlepPermission) {
    this.comment = obj && obj.comment || '';
    this.service = obj && obj.service || '';
    this.dodaacIds = obj && obj.dodaacIds || [];
  }
}
