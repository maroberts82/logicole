import {ImpactTypeRef} from './impact-type-ref.model';
import {ImpactReasonRef} from './impact-reason-ref.model';
import {ImpactArea} from './impact-area.model';
import {ImpactOccupant} from './impact-occupant.model';

export class Impact {
  public id: string;
  public typeRef: ImpactTypeRef;
  public reasonRef: ImpactReasonRef;
  public startDate: Date;
  public endDate: Date;
  public impactAreas: ImpactArea[];
  public impactOccupants: ImpactOccupant[];

  public durationMilliseconds: number = 0;
  public startDateDisplay: string = '';
  public endDateDisplay: string = '';
  public impactAreaDisplay: number = 0;
  public impactOccupantDisplay: number = 0;
  public durationDisplay: string = '';

  constructor(obj?: Impact) {
    this.id = obj && obj.id;
    this.typeRef = obj && obj.typeRef || new ImpactTypeRef();
    this.reasonRef = obj && obj.reasonRef || new ImpactReasonRef();
    this.startDate = obj && obj.startDate;
    this.endDate = obj && obj.endDate;
    this.impactAreas = obj && obj.impactAreas || [];
    this.impactOccupants = obj && obj.impactOccupants || [];

    this.durationMilliseconds = obj && obj.durationMilliseconds || 0;
    this.startDateDisplay = obj && obj.startDateDisplay || '';
    this.endDateDisplay = obj && obj.endDateDisplay || '';
    this.impactAreaDisplay = obj && obj.impactAreaDisplay || 0;
    this.impactOccupantDisplay = obj && obj.impactOccupantDisplay || 0;
    this.durationDisplay = obj && obj.durationDisplay || '';
  }

}
