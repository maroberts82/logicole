import {Component, OnInit} from '@angular/core';
import {InvExcessService} from '../../../services/inv-excess.service';
import {InvPotentialExcess} from '../../../models/inv-potential-excess.model';
import {LoggerService, NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-excess-report-excess-details',
  templateUrl: './inv-excess-report-excess-details.component.html',
  styles: []
})
export class InvExcessReportExcessDetailsComponent implements OnInit {

  public selectedPotentialExcessItem: InvPotentialExcess;
  public selectedPotentialExcessItemCopy: InvPotentialExcess;

  public collapseExcessInfoIsOpen: boolean = true;
  public confirmingDelete: boolean = false;
  public isExcessInfoFormEnabled: boolean = true;

  public reportedExcessFieldDescription: string = 'Reported Excess Quantity';

  constructor(private logger: LoggerService,
              public invExcessService: InvExcessService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.selectedPotentialExcessItem = new InvPotentialExcess(this.invExcessService.selectedPotentialExcessItem);
    this.selectedPotentialExcessItemCopy = new InvPotentialExcess(this.invExcessService.selectedPotentialExcessItem);
  }

  public goToInformationEditMode() {
    this.selectedPotentialExcessItem = new InvPotentialExcess(this.invExcessService.selectedPotentialExcessItem);
    this.selectedPotentialExcessItemCopy = new InvPotentialExcess(this.invExcessService.selectedPotentialExcessItem);
    this.reportedExcessFieldDescription = 'Reported Excess Quantity';
    this.invExcessService.excessDetailsSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.excessInformationFormIsValid()) {
      this.save();
      this.invExcessService.excessDetailsSectionEditable = false;
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    this.logger.debug(`InvExcessReportExcessDetailsComponent cancelInformationEdit() - this.selectedPotentialExcessItemCopy = ${JSON.stringify(this.selectedPotentialExcessItemCopy)}`);
    this.selectedPotentialExcessItem = this.selectedPotentialExcessItemCopy;
    this.invExcessService.excessDetailsSectionEditable = false;
  }

  public excessInformationFormIsValid() {
    /****
     let complete = true;
     if (this.selectedPotentialExcessItem.adjustmentToReportedExcessQty == null ||
     this.selectedPotentialExcessItem.adjustmentToReportedExcessQty < -(this.selectedPotentialExcessItem.reportedExcessQty) ||
     this.selectedPotentialExcessItem.adjustmentToReportedExcessQty > this.selectedPotentialExcessItem.potentialExcessQty) {
      complete = false;
    }
     return complete;
     ***/
    return true;
  }

  public save() {
    /***
     const savedReportedExcessQty = this.selectedPotentialExcessItem.reportedExcessQty;
     this.selectedPotentialExcessItem.reportedExcessQty += this.selectedPotentialExcessItem.adjustmentToReportedExcessQty;
     if (savedReportedExcessQty !== this.selectedPotentialExcessItem.reportedExcessQty) {
      this.reportedExcessFieldDescription = 'Reported Excess Quantity';
    }
     this.invExcessService.setSelectedPotentialExcessItem(this.selectedPotentialExcessItem);
     this.notificationService.successMsg('The Excess Details have been saved');
     ***/
  }
}

