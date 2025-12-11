import {TagRef} from '../../../../models/tag-ref.model';

export class ProjectAddition {
  public tagRefList: TagRef[] = [];

  constructor(obj?: ProjectAddition) {
    this.tagRefList = obj && obj.tagRefList || [];
  }
}
