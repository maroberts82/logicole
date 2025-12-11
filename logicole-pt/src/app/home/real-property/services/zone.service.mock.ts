import {LcDataWrapperComponent} from '@lc-common-components';
import {Zone} from '../space/models/zone.model';
import {Observable, of} from 'rxjs';

export class ZoneServiceMock {
  public areZonesLoading: boolean = false;
  public loadingZoneTypeList: boolean = false;
  public zonesWrapperComponent: LcDataWrapperComponent;
  public zoneSummariesStatus: string;
  public zoneTypeList: Array<any> = [];
  public zonesEdit: Zone[] = [];
  public currentZones: Zone[] = [];
  public selectedZone: Zone = new Zone();
  public editingFloorDetails: boolean = false;
  public canEditFloorActiveFlag: boolean = false;
  // public viewMode: SpaceFloorsViewMode = SpaceFloorsViewMode.ViewGridMode;
  public userIsAddingNewFloor: boolean = false;


  constructor() {
  }

  public loadZones(): void {

  }

  public loadZoneTypesList(): void {

  }

  public setSelectedZone(zone: Zone): void {

  }

  public getZoneById(zoneId: string): Observable<Zone> {
    return of(new Zone());
  }

  public deleteZoneById(zoneId: string): Observable<Zone> {
    return of(new Zone());
  }

  public addZone(zone: Zone): Observable<Zone> {
    return of(new Zone());
  }

  public updateZone(zone: Zone): Observable<Zone> {
    return of(new Zone());
  }
}
