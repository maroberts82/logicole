import {XwImage} from './xw-image.model';

export class XwFeature {

  public idx: number;
  public dmlssFeature: string;
  public logicoleFeature: string;
  public isCurrent: boolean;
  public xwImage: XwImage[];

  constructor(obj?: any) {
    this.dmlssFeature = obj && obj.dmlssFeature || '';
    this.logicoleFeature = obj && obj.logicoleFeature || '';
    this.isCurrent = obj && obj.isCurrent || '';
    this.xwImage = obj && obj.xwImage || [];

    let nextIdx = 0;
    for (const img of this.xwImage) {
      img.idx = nextIdx++;
    }

  }
}
