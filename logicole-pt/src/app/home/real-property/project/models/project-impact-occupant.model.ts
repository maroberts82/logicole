import {ImpactOccupant} from '../../../work-orders/models/impact-occupant.model';
import {SelectOption} from '../../../../models/select-option.model';

export class ProjectImpactOccupant extends ImpactOccupant {

  // PT only
  public selectedDepartment: SelectOption;
  public selectedService: SelectOption;
  public serviceList: SelectOption[] = [];

  public constructor(obj?: ProjectImpactOccupant) {
    super(obj);
    this.selectedDepartment = obj && obj.selectedDepartment || null;
    this.selectedService = obj && obj.selectedService || null;
    this.serviceList = obj && obj.serviceList || [];
  }
}
