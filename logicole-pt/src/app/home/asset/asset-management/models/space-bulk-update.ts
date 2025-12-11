import {SpaceRef} from '../../../real-property/space/models/space-ref.model';

export class SpaceBulkUpdate {
  public updateAction: string;
  public spaceRef: SpaceRef;

  constructor(obj?: any) {
    this.updateAction = obj && obj.updateAction || '';
    this.spaceRef = (obj && obj.hasOwnProperty('spaceRef')) ? obj.spaceRef : new SpaceRef();
  }
}
