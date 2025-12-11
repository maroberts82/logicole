import {TagRef} from '../../../../models/tag-ref.model';

export class RequirementAdditional {
  public id: string;
  public tagRefList: TagRef[];

  constructor(obj?: RequirementAdditional) {
    this.id = obj && obj.id || '';
    this.tagRefList = obj && obj.tagRefList || [];
  }
}
