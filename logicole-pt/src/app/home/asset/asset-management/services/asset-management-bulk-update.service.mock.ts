import {AssetSearchResult} from '../models/asset-search-result.model';
import {AssetManagementBulkUpdateResult} from '../models/asset-management-bulk-update-result.model';
import {HazardsBulkUpdate} from '../models/hazards-bulk-update.model';
import {Observable, of} from 'rxjs';
import {Asset} from '../models/asset.model';

export class AssetManagementBulkUpdateServiceMock {
  public selectedAssets: Array<AssetSearchResult> = [];
  public RECORD_STATUS_TYPE: string = 'Record Status';
  public RECORD_STATUS_FIELD: string = 'Record Status';
  public recordStatusFieldLabel: string = 'Record Status';
  public RECORD_STATUS_ACTIVE = 'Active';
  public RECORD_STATUS_INACTIVE = 'Inactive';
  public selectedBulkUpdateType: string = null;
  public isRecordStatusFieldSelected: boolean = false;
  public recordStatusUpdatedValue: string = '';
  public assetManagementBulkUpdateResults: Array<AssetManagementBulkUpdateResult> = [];
  public hazardsUpdatedValue: Array<HazardsBulkUpdate> = [];

  constructor() {
  }

  public clearBulkUpdateFields() {
  }

  public initializeRecordStatusField(): void {
  }

  private updateRecordStatus(): void {
  }

  private getIsActiveValue(recordStatusValue: string): boolean {
    return true;
  }

  public hasSelectedAssets(): boolean {
    return true;
  }

  private gotoBulkUpdateResults(): void {
  }

  public getBulkUpdateRecordType(): string {
    return '';
  }

  public isHazardsTypeSelected(): boolean {
    return true;
  }

  public getSelectedAssets(): Observable<Array<Asset>> {
    return of([]);
  }

  public getAllSameNomenclatureId(): string {
    return '';
  }

  public getAllSameFacilityId(): string {
    return '';
  }

  public getSelectedAssetIds(): Array<string> {
    return [];
  }

  public getAssetsByAssetIds(ids: Array<string>): Observable<Array<Asset>> {
    return of([]);
  }

}
