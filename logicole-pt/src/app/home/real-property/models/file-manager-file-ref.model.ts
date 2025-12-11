export class FileManagerFileRef {
  public id: string;
  public fileSize: number = 0.0;
  public filePath: string;
  public fileHash: number = 0;
  public isManaged: boolean = false;
  public uploadDateTime: Date;
  public uploadedBy: string;
  public uploadedFileName: string;
  public nodeId: string;
  public content: any;

  constructor(obj: FileManagerFileRef) {
    this.id = obj && obj.id || null;
    this.fileSize = obj && obj.fileSize || 0.0;
    this.filePath = obj && obj.filePath || null;
    this.fileHash = obj && obj.fileHash || 0;
    this.isManaged = obj && obj.isManaged || false;
    this.uploadDateTime = obj && obj.uploadDateTime || new Date();
    this.uploadedBy = obj && obj.uploadedBy || null;
    this.uploadedFileName = obj && obj.uploadedFileName || null;
    this.nodeId = obj && obj.nodeId || null;
    this.content = obj && obj.content || null;
  }
}
