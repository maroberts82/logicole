export class InvAttachedFile {
  public id: string;
  public uploadDateTime: Date;
  public uploadedFileName: string;
  public uploadedBy: string;
  public fileSize: number;

  constructor(obj?: InvAttachedFile) {
    this.id = obj && obj.id || '';
    this.uploadDateTime = obj && obj.uploadDateTime || new Date();
    this.uploadedFileName = obj && obj.uploadedFileName || '';
    this.uploadedBy = obj && obj.uploadedBy || '';
    this.fileSize = obj && obj.fileSize || 0;
  }
}
