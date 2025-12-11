import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {ElementConstants} from '../../../../constants';
import {ImpactArea} from '../../models/impact-area.model';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-impact-areas',
  templateUrl: './work-order-impact-areas.component.html'
})
export class WorkOrderImpactAreasComponent implements OnInit, OnChanges {

  @Input()
  public workOrder: WorkOrder;
  @Input() public isEditMode: boolean;

  public readonly removeImpactElement: string = ElementConstants.WORK_ORDERS_IMPACTS_REMOVE;

  constructor(public workOrdersService: WorkOrdersService, private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.prepare();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.prepare();
    }
  }

  private prepare() {
    if (this.workOrdersService.currentImpact && this.workOrdersService.currentImpact.impactAreas) {
      this.workOrdersService.currentImpact.impactAreas.forEach((impactArea) => {
        impactArea = new ImpactArea(impactArea);
        if (impactArea.pointOfContact) {
          impactArea.impactAreaRequired = true;
        }
      });
    } else {
      this.workOrdersService.currentImpact.impactAreas = [];
    }
  }

  public onPointOfContactChange(impactArea: ImpactArea) {
    impactArea.impactAreaRequired = !this.utilService.isNullOrEmpty(impactArea.pointOfContact);
  }

  public onNew(): void {
    if (!this.workOrdersService.currentImpact.impactAreas) {
      this.workOrdersService.currentImpact.impactAreas = [];
    }

    this.workOrdersService.currentImpact.impactAreas.push(new ImpactArea());
  }

  public onRemove(index: number): void {
    this.workOrdersService.currentImpact.impactAreas.splice(index, 1);
  }

  public isRequired(impactArea: ImpactArea): boolean {
    let required: boolean = false;
    if (!this.utilService.isNullOrEmpty(impactArea.pointOfContact) || impactArea.impactAreaRequired) {
      required = true;
    }
    return required;
  }
}
