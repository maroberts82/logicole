import {Component, OnInit, ViewChild} from '@angular/core';
import {LotManagementStateService} from '../services/lot-management-state.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {NotificationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-bulk-update-lot',
  templateUrl: './bulk-update-lot.component.html'
})
export class BulkUpdateLotComponent implements OnInit {

  @ViewChild('bulkUpdateLotForm') public bulkUpdateLotForm: NgForm;

  public selectedLotStatus: string;

  constructor(public lotManagementStateService: LotManagementStateService,
              private lotManagementApiService: LotManagementApiService,
              private stateNavigationService: StateNavigationService,
              private notificationService: NotificationService) { }

  public ngOnInit(): void {
  }

  public onSave(): void {

    for (let i = 0; i < this.lotManagementStateService.selectedSlepLots.length; i++) {
      this.lotManagementStateService.selectedSlepLots[i].status = this.selectedLotStatus;
    }

    this.lotManagementApiService.updateLotNumbers(this.lotManagementStateService.selectedSlepLots).subscribe(() => {
      this.notificationService.successMsg('Bulk update was successful.');
      this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_LOT_MANAGEMENT, null, true);
    }, () => {
      this.notificationService.errorMsg('Error performing the bulk update.');
    });
  }

  public onCancel(): void {
    this.stateNavigationService.back();
  }
}
