export class Step {

  public text: string;
  public idx: number;
  public imageFilename: string;
  public imageBase64: string;
  public imageURI: string;
  public imageAltTxt: string;
  public imageW: number;
  public imageHt: number;
  public imageWHRatio: number;
  public content: string;
  public bpmnIDs: string[];
  public isCurrent: boolean;

  constructor(obj?: any) {
    this.text = obj && obj.text || '';
    this.idx = obj && obj.idx || -1;
    this.imageFilename = obj && obj.imageFilename || null;
    this.imageBase64 = obj && obj.imageBase64 || null;
    this.imageURI = obj && obj.imageURI || null;
    this.imageAltTxt = obj && obj.imageAltTxt || 'No alt text';
    this.imageWHRatio = obj && obj.imageWHRatio || 1;
    this.bpmnIDs = obj && obj.bpmnIDs || [];
    this.content = obj && obj.content || null;
    this.isCurrent = false;

    this.imageW = null;
    this.imageHt = null;
  }

}
