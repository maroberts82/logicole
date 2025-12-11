import {Injectable} from '@angular/core';
import {FacilitySummary} from '../models/facility-summary.model';
import {BulkUpdateResults} from '../models/bulk-update-results';

@Injectable({
  providedIn: 'root'
})
export class FacilityBulkUpdateServiceMock {

  public isRecordStatusActiveSelected: boolean = false;
  public isRecordStatusInactiveSelected: boolean = false;

  public selectedFacilities: FacilitySummary[] = [];
  public selectedFacilityIds: string[] = [];

  public facilityBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor() {

  }

  public setRecordStatus(state: string): void {

  }

  public buildFacilityIds(): void {

  }

  public clearBulkUpdates(): void {
  }

  public initializeSelected(): void {

  }

  public goToFacilityBulkUpdateConfirm(): void {
  }

  public goToFacilityBulkUpdateResults(): void {
  }

  public reorderSelectedFacilities(): void {

  }

  public confirmBulkUpdates(): void {

  }
}
