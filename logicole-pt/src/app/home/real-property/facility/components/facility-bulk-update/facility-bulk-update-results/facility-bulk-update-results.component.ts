import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FacilityBulkUpdateService} from '../../../../services/facility-bulk-update.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {BulkUpdateResults} from '../../../../models/bulk-update-results';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-facility-bulk-update-results',
  templateUrl: './facility-bulk-update-results.component.html',
  styles: []
})
export class FacilityBulkUpdateResultsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public facilityBulkUpdateService: FacilityBulkUpdateService,
              private logger: LoggerService,
              private stateNavigationService: StateNavigationService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_BULK_UPDATE_RESULTS)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getFacilityName(failedFacilityId): string {
    let failedFacilityName: string = '';
    for (let i = 0; i < this.facilityBulkUpdateService.selectedFacilities.length; i++) {
      if (this.facilityBulkUpdateService.selectedFacilities[i].id === failedFacilityId) {
        failedFacilityName = this.facilityBulkUpdateService.selectedFacilities[i].name;
      }
    }
    return failedFacilityName;
  }

  public getSiteName(failedFacilityId): string {
    let failedSiteName: string = '';
    for (let i = 0; i < this.facilityBulkUpdateService.selectedFacilities.length; i++) {
      if (this.facilityBulkUpdateService.selectedFacilities[i].id === failedFacilityId) {
        failedSiteName = this.facilityBulkUpdateService.selectedFacilities[i].siteRef.name;
      }
    }
    return failedSiteName;
  }

  public goToFacilityManagement(): void {
    this.facilityBulkUpdateService.facilityBulkUpdateResults = new BulkUpdateResults();
    this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT);
  }
}
