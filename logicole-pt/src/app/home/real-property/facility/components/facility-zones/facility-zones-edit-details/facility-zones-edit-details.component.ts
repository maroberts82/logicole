import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from 'app/services/permission.service';
import {UtilService} from 'app/services/util.service';
import {ZoneService} from 'app/home/real-property/services/zone.service';
import {Subject} from 'rxjs';
import {SpaceLookupService} from '../../../../services/space-lookup.service';
import {takeUntil} from 'rxjs/operators';
import {ZoneTypeRef} from '../../../../space/models/zone-type-ref.model';
import {Zone} from 'app/home/real-property/space/models/zone.model';
import {FacilityZoneViewMode} from '../../../../models/facility-zone-view-mode.model';

@Component({
  selector: 'lc-facility-zones-edit-details',
  templateUrl: './facility-zones-edit-details.component.html'
})
export class FacilityZonesEditDetailsComponent implements OnInit {
  @Input() public zone: Zone = new Zone();
  @Input() public index: number;
  @Output() public viewModeChanged: EventEmitter<FacilityZoneViewMode> = new EventEmitter<FacilityZoneViewMode>();

  public userHasDeleteZonePermission: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private permissionService: PermissionService,
              private spaceLookupService: SpaceLookupService,
              private utilService: UtilService,
              public zoneService: ZoneService) {
  }

  public ngOnInit() {
    this.scrollToTop();
    this.userHasDeleteZonePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_ZONE_DELETE);
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public changeViewMode(newMode: FacilityZoneViewMode): void {
    if (this.viewModeChanged) {
      this.viewModeChanged.emit(newMode);
    }
  }

  public editZoneType_onValueChange(val: string, selectedZone: Zone) {
    if (!this.utilService.isNullOrEmpty(val)) {
      this.spaceLookupService.getZoneTypeById(val).pipe(takeUntil(this.destroy$)).subscribe(zoneType => {
        const zoneTypeRef: ZoneTypeRef = new ZoneTypeRef();
        zoneTypeRef.id = zoneType.id;
        zoneTypeRef.name = zoneType.name;
        zoneTypeRef.description = zoneType.description;
        zoneTypeRef.hashValue = zoneType.hashValue;
        selectedZone.zoneTypeRef = zoneTypeRef;
      });
    } else {
      selectedZone.zoneTypeRef.id = '';
      selectedZone.zoneTypeRef.name = '';
    }
  }

  public removeZone_onRemoveCallback(index: number) {
    if (!this.utilService.isNullOrEmpty(this.zoneService.zonesEdit[index])) {
      if (this.zoneService.zonesEdit[index].isNewRecord) {
        this.deleteNewZone(index);
      } else {
        this.zoneService.zonesEdit[index].isMarkedForDelete = true;
      }
    }
  }

  private deleteNewZone(index: number): void {
    if (!this.utilService.isNullOrEmpty(this.zoneService.zonesEdit[index])) {
      this.zoneService.zonesEdit.splice(index, 1);
    }
  }
}
