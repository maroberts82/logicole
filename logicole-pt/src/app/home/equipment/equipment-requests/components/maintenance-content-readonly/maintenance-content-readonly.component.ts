import {Component, OnInit, Input} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {TrainingItem} from '../../models/training-item.model';
import {ExtraItem} from '../../models/extra-item.model';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-maintenance-content-readonly',
  templateUrl: './maintenance-content-readonly.component.html'
})
export class MaintenanceContentReadonlyComponent implements OnInit {

  public reviewName: string = ElementConstants.EQUIP_REQUESTS_MAINTENANCE;
  public maintenanceSectionName = RequestSection.MAINTENANCE_INFORMATION;
  @Input() public isPrintView: boolean = false;

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.requestService.verifyMaintenanceForm(!!this.requestService.request.maintenanceInformation.installationRequired,
      !!this.requestService.request.maintenanceInformation.maintenanceExplanation,
      !!this.requestService.request.maintenanceInformation.tmdeRequired);
  }

  public getSupportTechs(): TrainingItem[] {
    return this.requestService.request.requestInformation.training.filter(trainee => trainee.trainees === 'Support Tech');
  }

  public getRepairParts(): ExtraItem[] {
    return this.requestService.request.requestInformation.extraItems.filter(part => part.type === 'Repair Part');
  }

}
