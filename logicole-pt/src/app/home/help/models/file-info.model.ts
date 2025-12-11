export class FileInfo {
  public description: string = '';
  public fileName: string = '';
  public fileSize: string = '';
  public uploadedBy: string = '';
  public uploadDate: Date;

  constructor(obj?: FileInfo) {
    this.description = obj && obj.description || '';
    this.fileName = obj && obj.fileName || '';
    this.fileSize = obj && obj.fileSize || '';
    this.uploadedBy = obj && obj.uploadedBy || '';
    this.uploadDate = obj && obj.uploadDate || null;
  }
}
