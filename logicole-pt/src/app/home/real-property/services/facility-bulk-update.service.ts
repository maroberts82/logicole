import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {FacilityService} from './facility.service';
import {FacilitySummary} from '../models/facility-summary.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {FacilityApiService} from './facility-api.service';
import {Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class FacilityBulkUpdateService {

  public isRecordStatusActiveSelected: boolean;

  public selectedFacilities: FacilitySummary[] = [];
  public selectedFacilityIds: string[] = [];

  public facilityBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor(private facilityApiService: FacilityApiService,
              private facilityService: FacilityService,
              private logger: LoggerService,
              private stateNavigationService: StateNavigationService) {

  }

  public setRecordStatus(state: string): void {
    this.buildFacilityIds();
    this.clearBulkUpdates();
    if (state === 'ACTIVE') {
      this.isRecordStatusActiveSelected = true;
    } else {
      this.isRecordStatusActiveSelected = false;
    }
    this.goToFacilityBulkUpdateConfirm();
  }

  public buildFacilityIds(): void {
    this.selectedFacilities = [];
    this.selectedFacilityIds = [];
    for (let i = 0; i < this.facilityService.selectedFacilitySummaries.length; i++) {
      const facilitySummary: FacilitySummary = this.facilityService.selectedFacilitySummaries[i];
      this.selectedFacilities.push(facilitySummary);
      this.selectedFacilityIds.push(facilitySummary.id);
    }
  }

  public clearBulkUpdates(): void {
    this.initializeSelected();
  }

  public initializeSelected(): void {
    this.isRecordStatusActiveSelected = false;
  }

  public goToFacilityBulkUpdateConfirm(): void {
    this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_BULK_UPDATE_CONFIRM);
  }

  public goToFacilityBulkUpdateResults(): void {
    this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_BULK_UPDATE_RESULTS);
  }

  public bulkUpdateFacilitiesActive(facilityIds: string[], cascade: boolean): Observable<BulkUpdateResults> {
    return this.facilityApiService.bulkUpdateFacilitiesActive(facilityIds, cascade);
  }

  public bulkUpdateFacilitiesInactive(facilityIds: string[]): Observable<BulkUpdateResults> {
    return this.facilityApiService.bulkUpdateFacilitiesInactive(facilityIds);
  }
}
