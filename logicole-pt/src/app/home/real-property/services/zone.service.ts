import {Injectable} from '@angular/core';
import {LcDataWrapperComponent} from '@lc-common-components';
import {SpaceService} from './space.service';
import {SpaceApiService} from './space-api.service';
import {StringArrayCaseInsensitiveSortPipe} from 'app/pipes/string-array-case-insensitive-sort.pipe';
import {LoggerService} from '@lc-services/*';
import {UtilService} from 'app/services/util.service';
import {Zone} from '../space/models/zone.model';
import {takeUntil} from 'rxjs/operators';
import {SpaceLookupService} from './space-lookup.service';
import {Observable, Subject} from 'rxjs';
import {FacilityService} from './facility.service';

@Injectable({
  providedIn: 'root'
})
export class ZoneService {
  public loadingZoneTypeList: boolean = false;
  public zoneTypeList: Array<any> = [];
  public zonesEdit: Zone[] = [];
  public selectedZone: Zone = new Zone();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public spaceService: SpaceService,
              public spaceApiService: SpaceApiService,
              public spaceLookupService: SpaceLookupService,
              public facilityService: FacilityService,
              public utilService: UtilService,
              public stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              public logger: LoggerService) {
  }

  public loadZoneTypesList(): void {
    this.loadingZoneTypeList = true;
    this.zoneTypeList = [];
    this.spaceLookupService.getAllZoneType().pipe(takeUntil(this.destroy$)).subscribe(zoneTypes => {
      for (const zoneType of zoneTypes) {
        this.zoneTypeList.push({
          text: zoneType.name,
          value: zoneType.id,
          sortBy: zoneType.name
        });
      }
      this.zoneTypeList = this.stringArrayCaseInsensitiveSortPipe.transform(this.zoneTypeList, 'text');
      this.loadingZoneTypeList = false;
    }, (error) => {
      this.loadingZoneTypeList = false;
    });
    this.loadingZoneTypeList = false;
  }

  public setSelectedZone(zone: Zone): void {
    this.selectedZone = new Zone(zone);
    this.logger.debug(`this.selectedZone: ${JSON.stringify(this.selectedZone)}`);
  }

  public getZoneById(zoneId: string): Observable<Zone> {
    return this.spaceApiService.getZoneById(zoneId);
  }

  public deleteZoneById(zoneId: string): Observable<Zone> {
    return this.spaceApiService.deleteZoneById(zoneId);
  }

  public addZone(zone: Zone): Observable<Zone> {
    return this.spaceApiService.addZone(zone);
  }

  public updateZone(zone: Zone): Observable<Zone> {
    return this.spaceApiService.updateZone(zone);
  }
}
