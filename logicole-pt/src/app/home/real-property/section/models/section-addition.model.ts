import {TagRef} from '../../../../models/tag-ref.model';
import {Section} from './section.model';

export class SectionAddition {
  public tagRefList: TagRef[] = [];
  public sectionId: string = '';

  constructor(obj?: Section){
    this.sectionId = obj && obj.id || '';
    if (obj && obj.tagRefList) {
      this.tagRefList = [];
      for (let i = 0; i < obj.tagRefList.length; i++) {
        this.tagRefList.push(new TagRef(obj.tagRefList[i]));
      }
    } else {
      this.tagRefList = [];
    }
  }
}
