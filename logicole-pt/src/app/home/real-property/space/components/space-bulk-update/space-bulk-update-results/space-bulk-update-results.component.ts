import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {BulkUpdateResults} from '../../../../models/bulk-update-results';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-space-bulk-update-results',
  templateUrl: './space-bulk-update-results.component.html',
  styles: []
})
export class SpaceBulkUpdateResultsComponent implements OnInit {

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public spaceBulkUpdateService: SpaceBulkUpdateService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_RESULTS)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT);
    }
  }

  public getRoomNumber(failedRoomId): string {
    let failedRoomNumber: string = '';
    for (let i = 0; i < this.spaceBulkUpdateService.selectedRooms.length; i++) {
      if (this.spaceBulkUpdateService.selectedRooms[i].id === failedRoomId) {
        failedRoomNumber = this.spaceBulkUpdateService.selectedRooms[i].identifier;
      }
    }
    return failedRoomNumber;
  }

  public getFacilityName(failedRoomId): string {
    let failedRoomFacilityName: string = '';
    for (let i = 0; i < this.spaceBulkUpdateService.selectedRooms.length; i++) {
      if (this.spaceBulkUpdateService.selectedRooms[i].id === failedRoomId) {
        failedRoomFacilityName = this.spaceBulkUpdateService.selectedRooms[i].facilityRef.name;
      }
    }
    return failedRoomFacilityName;
  }

  public goToSpaceManagement() {
    this.spaceBulkUpdateService.spaceBulkUpdateResults = new BulkUpdateResults();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT);
  }
}
