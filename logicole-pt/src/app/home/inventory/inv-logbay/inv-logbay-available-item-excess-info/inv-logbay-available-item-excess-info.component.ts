import {Component, OnInit} from '@angular/core';
import {InvExcessService} from '../../services/inv-excess.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-logbay-available-item-excess-info',
  templateUrl: './inv-logbay-available-item-excess-info.component.html',
  styles: []
})
export class InvLogbayAvailableItemExcessInfoComponent implements OnInit {

  public collapseExcessInfoIsOpen: boolean = true;
  public confirmingDelete: boolean = false;
  public isExcessInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = false;

  constructor(public invExcessService: InvExcessService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
  }

  public goToInformationEditMode() {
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
      this.notificationService.successMsg('The Available Item Excess Info has been saved');
    }
  }
}
