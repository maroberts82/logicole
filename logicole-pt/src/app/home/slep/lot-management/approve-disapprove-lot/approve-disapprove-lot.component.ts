import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {SlepLot} from '../../models/slep-lot';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'approve-disapprove-lot',
  templateUrl: './approve-disapprove-lot.component.html'
})
export class ApproveDisapproveLotComponent implements OnInit {

  private transitionParams: any;

  public slepLot: SlepLot = new SlepLot();
  public submitting: boolean = false;

  constructor(private loggerService: LoggerService,
              private lotManagementApiService: LotManagementApiService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService,
              private transition: Transition) {
  }

  public ngOnInit(): void {

    this.transitionParams = this.transition.params();
    const slepLot = this.transitionParams.slepLot;

    if (slepLot) {
      this.lotManagementApiService.getLotNumberDetails(slepLot.nsn, slepLot.lotNum).subscribe(
        result => {
          this.slepLot = result;
        }
      );
    }
  }

  public submit(action: string): void {
    this.submitting = true;

    // TODO: Do not hard code status descriptions
    let successMsg: string = '';
    if (action === 'approve') {
      // Do not allow Lots to be approved if Manufacturer value is -- NOT AVAILABLE --
      if (this.slepLot.manufacturer === '-- NOT AVAILABLE --') {
        this.notificationService.errorMsg('The Manufacturer cannot be -- NOT AVAILABLE --. Please edit the Lot and enter the correct value for Manufacturer.');
        this.submitting = false;
        return;
      } else if (!this.slepLot.origExpDate) {
        this.submitting = false;
        this.notificationService.errorMsg('Original Expiration Date is required. Please edit the Lot and enter the Original Expiration Date.');
        return;
      } else if (!this.slepLot.ndc) {
        this.submitting = false;
        this.notificationService.errorMsg('NDC is required. Please edit the Lot and enter the NDC.');
        return;
      } else {
        this.slepLot.status = 'NOT ENOUGH INV (LESS THAN $10K) TO TEST. BUDGET TO REPLACE';
        successMsg = 'Lot has been approved.';
      }
    } else if (action === 'disapprove') {
      this.slepLot.status = 'NEW LOT NUMBER, DISAPPROVED';
      successMsg = 'Lot has been disapproved.';
    } else if (action === 'rejected') {
      this.slepLot.status = 'REJECTED - ADDITIONAL PHOTO REQUIRED FOR VERIFICATION';
      successMsg = 'Lot has been rejected - additional photo required for verification.';
    }

    this.lotManagementApiService.approveRejectLotNumber(this.slepLot).subscribe(() => {
      this.notificationService.successMsg(successMsg);
      this.submitting = false;
      this.goToLotManagement();
    }, () => {
      this.submitting = false;
    });
  }

  public goToLotManagement(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_LOT_MANAGEMENT, null, true);
  }
}
