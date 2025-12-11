import {Component, Input, OnInit} from '@angular/core';
import {InvExcessService} from '../../../services/inv-excess.service';
import {InvExcess} from '../../../models/inv-excess.model';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-excess-request-excess-details',
  templateUrl: './inv-excess-request-excess-details.component.html',
  styles: []
})
export class InvExcessRequestExcessDetailsComponent implements OnInit {

  @Input() public excessDetailsType: string = 'DEFAULT';

  public selectedExcessRequestItem: InvExcess;
  public excessRequestItemCopy: InvExcess;

  public collapseExcessInfoIsOpen: boolean = true;
  public confirmingDelete: boolean = false;
  public isExcessInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = false;

  constructor(private invExcessService: InvExcessService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.excessRequestItemCopy = new InvExcess(this.invExcessService.getSelectedExcessRequestItem());
    this.selectedExcessRequestItem = new InvExcess(this.invExcessService.getSelectedExcessRequestItem());

    if (this.excessDetailsType === 'DEFAULT') {
      this.excessDetailsType = 'DETAILS';
    }
  }

  public goToInformationEditMode() {
    this.selectedExcessRequestItem = new InvExcess(this.invExcessService.getSelectedExcessRequestItem());
    this.informationSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.excesstInformationFormIsValid()) {
      this.save();
      this.informationSectionEditable = false;
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    // this.logger.debug(`InvExcessRequestExcessDetailsComponent cancelInformationEdit() - this.excessRequestItemCopy = ${JSON.stringify(this.excessRequestItemCopy)}`);
    this.selectedExcessRequestItem = new InvExcess(this.excessRequestItemCopy);
    this.informationSectionEditable = false;
  }

  public excesstInformationFormIsValid() {
    return true;
  }

  public verifyExcessInformationForm() {
    return true;
  }

  public save() {
    if (this.excesstInformationFormIsValid()) {
      this.invExcessService.setSelectedExcessRequestItem(this.selectedExcessRequestItem);
      this.notificationService.successMsg('The Excess Details have been saved');
    }
  }
}


