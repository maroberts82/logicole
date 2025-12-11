import {Injectable} from '@angular/core';
import {Site} from '../../real-property/models/site.model';
import {FacilitySummary} from '../../real-property/models/facility-summary.model';
import {WorkOrder} from '../models/work-order.model';

@Injectable({
  providedIn: 'root'
})
export class WorkOrderPrioritizationStateService {

  public selectedSite: Site;
  public selectedFacility: FacilitySummary;
  public priorityGroupIdSelected: string;
  public classificationTypeIdSelected: string;
  public workOrders: WorkOrder[];

  constructor() {
  }

  public clear(): void {
    this.selectedSite = null;
    this.selectedFacility = null;
    this.priorityGroupIdSelected = null;
    this.classificationTypeIdSelected = null;
    this.workOrders = [];
  }
}
