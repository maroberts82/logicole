export class PackageUploadSummary {
  public uploadKey: string;
  public uploadType: string;
  public ticket: string;
  public appArea: string;
  public filename: string;
  public status: string;
  public comment: string;
  public date: Date;
  public dateTimeStr: string;
  public helpContentHash: { [key: string]: string};
  public files: Array<string>;
  public contextMaps: Array<string>;
  public exceptions: Array<string>;

  constructor(obj?: any) {
    this.uploadKey = obj && obj.uploadKey || null;
    this.uploadType = obj && obj.uploadType || null;
    this.ticket = obj && obj.ticket || null;
    this.appArea = obj && obj.appArea || null;
    this.filename = obj && obj.filename || null;
    this.status = obj && obj.status || null;
    this.comment = obj && obj.comment || null;
    this.date = obj && obj.date || null;
    this.helpContentHash = obj && obj.helpContentHash || {};
    this.files = obj && obj.files || [];
    this.contextMaps = obj && obj.contextMaps || [];
    this.exceptions = obj && obj.exceptions || [];
  }
}
