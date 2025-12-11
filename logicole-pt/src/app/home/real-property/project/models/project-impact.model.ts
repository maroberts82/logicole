import {ProjectImpactOccupant} from './project-impact-occupant.model';
import {ProjectImpactArea} from './project-impact-area.model';

export class ProjectImpact {
  public id: string;
  public impactReason: string;
  public impactType: string;
  public impactStartDate: Date;
  public impactEndDate: Date;
  public impactAreaList: ProjectImpactArea[] = [];
  public impactOccupantList: ProjectImpactOccupant[] = [];

  // PT Only
  public durationMilliseconds: number = 0;
  public durationText: string = '';

  constructor(obj?: ProjectImpact) {
    this.id = obj?.id || null;
    this.impactReason = obj?.impactReason || null;
    this.impactType = obj?.impactType || null;
    this.impactStartDate = obj?.impactStartDate ? new Date(obj.impactStartDate) : null;
    this.impactEndDate = obj?.impactEndDate ? new Date(obj.impactEndDate) : null;
    this.impactAreaList = obj?.impactAreaList?.map(area => new ProjectImpactArea(area)) || [];
    this.impactOccupantList = obj?.impactOccupantList?.map(occupant => new ProjectImpactOccupant(occupant)) || [];

    // PT Only
    this.durationMilliseconds = obj?.durationMilliseconds || 0;
    this.durationText = obj?.durationText || '';
  }
}
