export class XwImage {

  public idx: number;
  public description: string;
  public imageFilename: string;
  public imageBase64: string;
  public imageAltTxt: string;
  public imageW: number;
  public imageHt: number;
  public imageURI: string;
  public imageWHRatio: number;
  public isCurrent: boolean;
//  public text: string;
//  public content: string;

  constructor(obj?: any) {
    this.description = obj && obj.description || '';
    this.imageFilename = obj && obj.imageFilename || '';
    this.imageBase64 = obj && obj.imageBase64 || '';
    this.imageAltTxt = obj && obj.imageAltTxt || '';
    this.imageW = obj && obj.imageW || '';
    this.imageHt = obj && obj.imageHt || '';
    this.imageURI = obj && obj.imageURI || '';
    this.imageWHRatio = obj && obj.imageWHRatio || '';
    this.isCurrent = obj && obj.isCurrent || '';
  }
}
