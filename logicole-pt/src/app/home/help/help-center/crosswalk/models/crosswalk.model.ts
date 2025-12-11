import {XwFeature} from './xw-feature.model';

export class Crosswalk {

  public id: string;
  public title: string;
  public xwFeature: XwFeature[];

  constructor(obj?: any) {
    this.title = obj && obj.title || '';
    this.xwFeature = obj && obj.xwFeature || [];

    this.xwFeature.sort((a, b) => {
      return a.dmlssFeature.localeCompare(b.dmlssFeature);
    })

    let nextIdx = 0;
    for (const feature of this.xwFeature) {
      this.xwFeature[nextIdx] = new XwFeature(feature);
      this.xwFeature[nextIdx].idx = nextIdx++;
    }
  }

}
