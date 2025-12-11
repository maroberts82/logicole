import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {Zone} from '../../../../../../real-property/space/models/zone.model';
import {TextValue} from '../../../../../../../models/text-value.model';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-zone',
  templateUrl: './zone.component.html',
  styleUrls: []
})
export class ZoneComponent implements OnInit , OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingZones: boolean = false;
  public isAllSameFacility: boolean = false;

  private zones: Array<Zone> = [];
  public zoneOptions: Array<TextValue> = [];
  public selectedZone: TextValue = null;

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.isAllSameFacility = this.getAllSameFacility();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllSameFacility(): boolean {
    return this.assetManagementBulkUpdateService.selectedAssets
      .map(asset => asset.locationInformation.facilityRef.id)
      .every((id, index, array) => id === array[0]);
  }

  public initializeZoneField(): void {
    this.loadZones();
    this.zones = null;
    this.assetManagementBulkUpdateService.zoneUpdatedValue = null;
    this.assetManagementBulkUpdateService.zoneIdUpdatedValue = null;
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  private loadZones(): void {
    if (this.getAllSameFacility()) {
      const facilityId = this.assetManagementBulkUpdateService.selectedAssets[0].locationInformation.facilityRef.id;
      this.getZones(facilityId);
    }
  }

  private getZones(facilityId: string): void {
    this.assetManagementBulkUpdateService.locationUpdatedValue.zoneRef = null;
    if (facilityId) {
      this.isLoadingZones = true;
      this.assetService.getZonesByFacilityIds([facilityId]).pipe(
        tap(() => this.isLoadingZones = false),
        takeUntil(this.destroy$)
      ).subscribe(results => {
        const activeResults = results;
        this.zones = this.utilService.sortByName(activeResults, 'name');
        this.zoneOptions = this.zones.map(zone => {
          return {
            text: `${zone.name} - ${zone.description}`,
            value: zone.id
          };
        });
      });
    } else {
      this.zoneOptions = [];
    }
  }

  public onZoneChange(event): void {
    const zoneId = event && event.value || null;
    this.assetManagementBulkUpdateService.zoneUpdatedValue = this.selectedZone.text;
    this.assetManagementBulkUpdateService.zoneIdUpdatedValue = zoneId;
  }

}
