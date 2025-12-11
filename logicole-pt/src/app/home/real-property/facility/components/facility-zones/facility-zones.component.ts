import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges} from '@angular/core';
import {UtilService} from 'app/services/util.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {FacilityRef} from '../../../models/facility-ref.model';
import {ZoneService} from '../../../services/zone.service';
import {finalize, switchMap, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {FacilityService} from '../../../services/facility.service';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {Zone} from 'app/home/real-property/space/models/zone.model';
import {ZoneTypeRef} from '../../../space/models/zone-type-ref.model';
import {FacilityZoneViewMode} from '../../../models/facility-zone-view-mode.model';
import {Facility} from '../../../models/facility.model';
import {SpaceService} from '../../../services/space.service';

@Component({
  selector: 'lc-facility-zones',
  templateUrl: './facility-zones.component.html'
})
export class FacilityZonesComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public facility: Facility;

  @Output() public showBackButtonChanged: EventEmitter<boolean> = new EventEmitter<boolean>();

  public editingZones: boolean = false;
  public userHasNewZonePermission: boolean = false;
  public userHasEditZonePermission: boolean = false;
  public areZonesLoading: boolean = false;

  public currentZones: Zone[] = [];

  private facilityUpdated$: Subject<string> = new Subject<string>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public facilityService: FacilityService,
              private spaceService: SpaceService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService,
              public zoneService: ZoneService) {

  }

  public ngOnInit() {
    this.userHasNewZonePermission = false;
    this.userHasEditZonePermission = false;
    this.userHasNewZonePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_ZONE_CREATE);
    this.userHasEditZonePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_ZONE_UPDATE);
    this.loadZones();
    this.facilityUpdated$.next(this.facility.id);
    this.zoneService.loadZoneTypesList();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.facility && !changes.facility.firstChange) {
      if (!this.utilService.compareObjectsById(changes.facility.currentValue, changes.facility.previousValue)) {
        this.facilityUpdated$.next(changes.facility.currentValue.id);
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadZones(): void {
    this.facilityUpdated$
      .pipe(
        switchMap(facilityId => {
          this.areZonesLoading = true;
          return this.spaceService.getZonesByFacilityId(facilityId).pipe(
            finalize(() => this.areZonesLoading = false)
          );
        }),
        takeUntil(this.destroy$)
      )
      .subscribe((zoneList: Zone[]) => {
        this.currentZones = [];
        for (let i = 0; i < zoneList.length; i++) {
          const zoneSummary: Zone = zoneList[i];
          this.currentZones[i] = new Zone(zoneSummary);
        }
        this.currentZones = this.stringArrayCaseInsensitiveSortPipe.transform(this.currentZones, 'name');
      });
  }

  public zonesEditButton_onClick(): void {
    this.zoneService.zonesEdit = [];
    this.currentZones.forEach((zone) => {
      this.zoneService.zonesEdit.push(new Zone(zone));
    });
    if (this.zoneService.zonesEdit.length === 0) {
      this.zonesAddButton_onClick();
    }
    this.setEditing(true);
  }

  public zonesAddButton_onClick(): void {
    const newZone: Zone = new Zone();
    const newFacilityRef: FacilityRef = new FacilityRef();
    newFacilityRef.id = this.facilityService.selectedFacility.id;
    newFacilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
    newFacilityRef.name = this.facilityService.selectedFacility.name;
    newFacilityRef.siteDodaac = this.facilityService.selectedFacility.siteDodaac;
    newZone.zoneTypeRef.id = null;
    newZone.facilityRef = newFacilityRef;
    newZone.isNewRecord = true;
    this.zoneService.zonesEdit.splice(0, 0, newZone);
  }

  public zonesCancelButton_onClick(): void {
    this.zoneService.zonesEdit = [];
    this.setEditing(false);
  }

  public zonesSaveButton_onClick(): void {
    if (this.isValid()) {
      this.currentZones = [];
      for (let i = this.zoneService.zonesEdit.length - 1; i >= 0; i--) {
        if (this.zoneService.zonesEdit[i].isMarkedForDelete) {
          if (!this.utilService.isNullOrEmpty(this.zoneService.zonesEdit[i].id)) {
            // Delete Zone
            this.deleteZone(this.zoneService.zonesEdit[i]);
          }
        } else {
          if (this.utilService.isNullOrEmpty(this.zoneService.zonesEdit[i].id)) {
            // Add Zone
            this.addZone(this.zoneService.zonesEdit[i]);
          } else {
            // Update Zone
            this.updateZone(this.zoneService.zonesEdit[i]);
          }
        }
      }
      this.notificationService.successMsg('Facility Zones saved');
      this.setEditing(false);
      this.zoneService.zonesEdit = [];
    }
  }

  public isValid(): boolean {
    let isValid: boolean = true;
    for (let i = 0; i < this.zoneService.zonesEdit.length; i++) {
      const zone: Zone = this.zoneService.zonesEdit[i];
      if (this.utilService.isNullOrEmpty(zone.name)) {
        isValid = false;
        this.notificationService.errorMsg('Zone Name is required');
        break;
      } else if (this.utilService.isNullOrEmpty(zone.zoneTypeRef.id)) {
        isValid = false;
        this.notificationService.errorMsg('Zone Type is required');
        break;
      } else if (this.zoneHasDuplicates()) {
        isValid = false;
        this.notificationService.errorMsg('Zone contains duplicates');
        break;
      }
    }
    return isValid;
  }

  private zoneHasDuplicates(): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.zoneService.zonesEdit)) {
      for (let i = 0; i < this.zoneService.zonesEdit.length; i++) {
        isDuplicate = this.checkDuplicateZone(i, this.zoneService.zonesEdit[i].zoneTypeRef.id, this.zoneService.zonesEdit[i].name);
        if (isDuplicate) {
          break;
        }
      }
    }
    return isDuplicate;
  }

  private checkDuplicateZone(index: number, id: string = null, name: string = null): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(id) && !this.utilService.isNullOrEmpty(name)) {
      for (let i = 0; i < this.zoneService.zonesEdit.length; i++) {
        if (i !== index && this.zoneService.zonesEdit[i].zoneTypeRef.id === id && this.zoneService.zonesEdit[i].name === name) {
          isDuplicate = true;
          break;
        }
      }
    }
    return isDuplicate;
  }

  public onViewModeChanged(newViewMode: FacilityZoneViewMode): void {
    if (this.showBackButtonChanged) {
      this.showBackButtonChanged.emit(true);
    }
  }

  private deleteZone(zoneDelete: Zone): void {
    this.zoneService.deleteZoneById(zoneDelete.id).pipe(takeUntil(this.destroy$)).subscribe(zone => {
    });
  }

  private updateZone(zoneUpdate: Zone): void {
    this.zoneService.updateZone(zoneUpdate).pipe(takeUntil(this.destroy$)).subscribe(zone => {
      this.setZone(zone);
    });
  }

  private addZone(zoneAdd: Zone): void {
    this.zoneService.addZone(zoneAdd).pipe(takeUntil(this.destroy$)).subscribe(zone => {
      this.setZone(zone);
    });
  }

  private setZone(zone: Zone) {
    const zoneData: Zone = new Zone();
    zoneData.facilityRef = new FacilityRef(zone.facilityRef);
    zoneData.id = zone.id;
    zoneData.name = zone.name;
    zoneData.description = zone.description;
    zoneData.zoneTypeRef = new ZoneTypeRef(zone.zoneTypeRef);
    this.currentZones.push(zoneData);
    this.currentZones = this.stringArrayCaseInsensitiveSortPipe.transform(this.currentZones, 'name');
  }

  private setEditing(isEditing: boolean): void {
    this.editingZones = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
