import {Component, OnDestroy, OnInit} from '@angular/core';
import {SpaceService} from '../../../../../../real-property/services/space.service';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {ZonesBulkUpdate} from '../../../../models/zones-bulk-update';
import {Zone} from '../../../../../../real-property/space/models/zone.model';
import {TextValue} from '../../../../../../../models/text-value.model';

@Component({
  selector: 'equipment-record-bulk-update-space-zones',
  templateUrl: './space-zones.component.html',
  styles: []
})
export class SpaceZonesComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public allSameFacilityId: string = null;

  public allAvailableZones: Zone[] = [];
  public zoneOptions: TextValue[] = [];
  public availableZoneOptions: TextValue[] = [];

  public loadingZones: boolean = false;

  constructor(private spaceService: SpaceService,
              private utilService: UtilService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.allSameFacilityId = this.assetManagementBulkUpdateService.getAllSameFacilityId();
    this.subscribeToRefreshZones();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToRefreshZones() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.assetManagementBulkUpdateService.refreshSpaceZonesList$,
      this.loadZones.bind(this));
  }

  public loadZones(): void {
    this.allAvailableZones = [];
    if (this.allSameFacilityId) {
      this.loadingZones = true;
      this.spaceService.getZonesByFacilityIds(Array.of(this.allSameFacilityId))
        .pipe(
          takeUntil(this.destroy$),
          tap(_ => this.loadingZones = false)
        ).subscribe(zones => {
          this.allAvailableZones = this.utilService.sortByName(zones, 'name');
          this.zoneOptions = this.allAvailableZones.map(zone => {
            return {
              text: `${zone.name} - ${zone.description}`,
              value: zone.id
            };
          });
          this.getAvailableZones();
        });
    }
  }

  public addZoneUpdate(): void {
    const zonesBulkUpdate: ZonesBulkUpdate = new ZonesBulkUpdate({updateAction: 'ADD'});
    this.assetManagementBulkUpdateService.spaceZonesUpdatedValue.push(zonesBulkUpdate);
    this.getAvailableZones();
  }

  public removeZoneUpdate(index: number): void {
    if (!this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.spaceZonesUpdatedValue[index])) {
      this.assetManagementBulkUpdateService.spaceZonesUpdatedValue.splice(index, 1);
    }
    this.getAvailableZones();
  }

  public setZoneUpdate(zoneUpdate: ZonesBulkUpdate, option: TextValue): void {
    if (option) {
      zoneUpdate.zoneId = option.value;
    } else {
      zoneUpdate.zoneId = '';
    }
    this.getAvailableZones();
  }

  public getAvailableZones(): void {
    const unavailableZones = this.assetManagementBulkUpdateService.spaceZonesUpdatedValue.map(value => value.zoneId);
    this.availableZoneOptions = this.zoneOptions.filter(option => unavailableZones.indexOf(option.value) === -1);
  }
}
