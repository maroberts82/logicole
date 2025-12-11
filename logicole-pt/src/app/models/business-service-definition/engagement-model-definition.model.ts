import {RoleRef} from '@lc-app-models';
import {EEngagementModel} from './e-engagement-model.enum';

export class EngagementModelDefinition {
  public eEngagementModel: EEngagementModel;
  public roleRefs: Array<RoleRef>;

  constructor(obj?: any);
  constructor(obj?: EngagementModelDefinition) {

    this.eEngagementModel = obj && obj.eEngagementModel || null;
    this.roleRefs = obj && obj.roleRefs || new Array<RoleRef>();
  }



}
