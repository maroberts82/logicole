import {ImpactArea} from '../../../work-orders/models/impact-area.model';

export class ProjectImpactArea extends ImpactArea {

  // PT only
  public isMarkedForDelete: boolean = false;

  public constructor(obj?: ProjectImpactArea) {
    super(obj);
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
