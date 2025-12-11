
export class CachedResource {
  public key: string;
  public fileType: string;
  public data: string;
  public usageCount: number;
  public size: number;
  public created: number;
  public lastUsed: number;

  constructor(key: string, fileType: string, data: any, isBase64: boolean) {
    this.key = key;
    this.fileType = fileType;
    this.data = data;
    this.size = (data) ? ((isBase64 && data.base64Str) ? data.base64Str.length : data.length) : 0;
    this.usageCount = 1;
    this.created = Date.now();
    this.lastUsed = this.created;
  }
}
