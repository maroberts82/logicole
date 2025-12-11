import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {AssetService} from '../../../services/asset.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Subject} from 'rxjs';
import {Asset} from '../../../models/asset.model';
import {AssetLocationInformation} from '../../../models/asset-location-information.model';
import {takeUntil} from 'rxjs/operators';
import {ZoneRef} from '../../../../../real-property/space/models/zone-ref.model';
import {FacilityRef} from '../../../../../real-property/models/facility-ref.model';
import {SpaceRef} from '../../../../../real-property/space/models/space-ref.model';
import {AssetApiService} from '../../../services/asset-api.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SiteRef} from '../../../../../real-property/models/site-ref.model';
import {SiteInstallation} from '../../../../../real-property/models/site-installation.model';
import {Zone} from '../../../../../real-property/space/models/zone.model';
import {TextValue} from '../../../../../../models/text-value.model';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-location',
  templateUrl: './location.component.html',
  styleUrls: []
})
export class LocationComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output() public locationChanged: EventEmitter<void> = new EventEmitter<void>();
  public collapsed: boolean = false;
  public isLocationEditable: boolean = true;
  public assetCopy: Asset;
  public isLocationEditing: boolean = false;
  public hasDrawing: boolean = false;
  public canViewDrawing: boolean = false;

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild('editLocationForm') public editLocationForm: NgForm;

  constructor(public assetService: AssetService,
              private assetApiService: AssetApiService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.assetService.loadAllActiveInstallations();
    this.initializeLocationInformation();
    this.assetService.isRoomDisabled = true;
    this.assetService.isSiteDisabled = true;
    this.assetService.isFacilityDisabled = true;
    this.assetService.isRoomDisabled = true;
    this.assetService.isZonesDisabled = true;

    this.canViewDrawing = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_DRAWING_VIEW);

    if (this.canViewDrawing){
      const getSpaceRefId = this.assetService.selectedAsset.locationInformation.spaceRef.id;
      if (getSpaceRefId) {
        this.assetApiService.getFloorBySpaceId(getSpaceRefId).subscribe( floor => {
          this.hasDrawing = (floor && floor.drawing) ? true : false;
        });
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editLocationInformation() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isLocationEditing = true;
    this.assetService.editingAnyComponent = true;

    if (!this.assetService.selectedAsset.locationInformation.zoneRef) {
      this.assetService.selectedAsset.locationInformation.zoneRef = new ZoneRef();
    }

    if (this.assetService.selectedAsset.locationInformation && this.assetService.selectedAsset.locationInformation.installationRef
      && this.assetService.selectedAsset.locationInformation.installationRef.id) {
      this.assetService.loadSiteRefsForInstallation(this.assetService.selectedAsset.locationInformation.installationRef.id);
      this.assetService.isSiteDisabled = false;

      if (this.assetService.selectedAsset.locationInformation && this.assetService.selectedAsset.locationInformation.installationSiteRef
        && this.assetService.selectedAsset.locationInformation.installationSiteRef.rpsuid) {
        this.assetService.loadActiveFacilitiesForSiteUid(this.assetService.selectedAsset.locationInformation.installationSiteRef.rpsuid);
        this.assetService.isFacilityDisabled = false;
        if (this.assetService.selectedAsset.locationInformation && this.assetService.selectedAsset.locationInformation.facilityRef
          && this.assetService.selectedAsset.locationInformation.facilityRef.id) {
          this.assetService.loadRooms(this.assetService.selectedAsset.locationInformation.facilityRef.id);
          this.assetService.loadZones(this.assetService.selectedAsset.locationInformation.facilityRef.id);
          this.assetService.isRoomDisabled = false;
          this.assetService.isZonesDisabled = false;
        }
      }
    } else {
      this.assetService.isSiteDisabled = true;
      this.assetService.isFacilityDisabled = true;
      this.assetService.isRoomDisabled = true;
      this.assetService.isZonesDisabled = true;

    }
  }

  public cancelLocationEdit() {
    this.isLocationEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.utilService.deepCopy(this.assetCopy);

    if (this.assetService.selectedAsset.locationInformation && this.assetService.selectedAsset.locationInformation.installationRef
      && this.assetService.selectedAsset.locationInformation.installationRef.id) {
      this.assetService.isSiteDisabled = false;

      if (this.assetService.selectedAsset.locationInformation && this.assetService.selectedAsset.locationInformation.installationSiteRef
        && this.assetService.selectedAsset.locationInformation.installationSiteRef.rpsuid) {
        this.assetService.isFacilityDisabled = false;
        if (this.assetService.selectedAsset.locationInformation && this.assetService.selectedAsset.locationInformation.facilityRef
          && this.assetService.selectedAsset.locationInformation.facilityRef.id) {
          this.assetService.isRoomDisabled = false;
          this.assetService.isZonesDisabled = false;
        }
      }
    } else {
      this.assetService.isSiteDisabled = true;
      this.assetService.isFacilityDisabled = true;
      this.assetService.isRoomDisabled = true;
      this.assetService.isZonesDisabled = true;

    }
  }

  public isRoomInvalid(): boolean {
    return (this.utilService.isNullOrEmpty(this.assetService.selectedAsset.locationInformation.spaceRef.identifier) &&
      this.utilService.isNullOrEmpty(this.assetService.selectedAsset.locationInformation.otherLocation));
  }

  public saveLocationInformation(): void {
    if (this.editLocationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editLocationForm));
    } else if (this.isRoomInvalid()) {
      this.notificationService.warningMsg('Either Room Number or Other Location is required.');
    } else {
      if ((this.assetCopy.assetGroupRef && !this.utilService.isStringNullOrEmpty(this.assetCopy.assetGroupRef.id)) &&
        (this.assetCopy.locationInformation.installationRef.id !== this.assetService.selectedAsset.locationInformation.installationRef.id
        || this.assetCopy.locationInformation.installationSiteRef.id !== this.assetService.selectedAsset.locationInformation.installationSiteRef.id
        || this.assetCopy.locationInformation.facilityRef.id !== this.assetService.selectedAsset.locationInformation.facilityRef.id)) {
        this.locationChanged.emit();
      } else {
        this.assetService.saveLocationInformation(this.assetService.selectedAsset.id, this.assetService.selectedAsset.locationInformation)
          .pipe(takeUntil(this.destroy$)).subscribe((asset: Asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Location information saved');
          this.isLocationEditing = false;
          this.assetService.editingAnyComponent = false;
        });
      }
    }
  }

  private initializeLocationInformation(): void {
    if (!this.assetService.selectedAsset.locationInformation) {
      this.assetService.selectedAsset.locationInformation = new AssetLocationInformation();
    }
    if (!this.assetService.selectedAsset.locationInformation.facilityRef) {
      this.assetService.selectedAsset.locationInformation.facilityRef = new FacilityRef();
    }
    if (!this.assetService.selectedAsset.locationInformation.installationRef) {
      this.assetService.selectedAsset.locationInformation.installationRef = new SiteInstallation();
    }
    if (!this.assetService.selectedAsset.locationInformation.installationSiteRef) {
      this.assetService.selectedAsset.locationInformation.installationSiteRef = new SiteRef();
    }
    if (!this.assetService.selectedAsset.locationInformation.spaceRef) {
      this.assetService.selectedAsset.locationInformation.spaceRef = new SpaceRef();
    }
    if (!this.assetService.selectedAsset.locationInformation.zoneRef) {
      this.assetService.selectedAsset.locationInformation.zoneRef = new ZoneRef();
    }
  }

  public getZoneRefName(): string {
    let name: string = '';
    if (this.assetService.selectedAsset.locationInformation && this.assetService.selectedAsset.locationInformation.zoneRef && this.assetService.selectedAsset.locationInformation.zoneRef.name) {
      name = this.assetService.selectedAsset.locationInformation.zoneRef.name + ' - '
        + this.assetService.selectedAsset.locationInformation.zoneRef.description;
    }
    return name;
  }

  public setZoneRef(zoneData: TextValue): void {
    if (zoneData) {
      const zone: Zone = this.assetService.zones.find(x => x.id === zoneData.value);
      this.assetService.selectedAsset.locationInformation.zoneRef = {
        description: zone.description,
        id: zone.id,
        name: zone.name,
        hashValue: 0,
        zoneTypeRef: zone.zoneTypeRef,
        isNewRecord: zone.isNewRecord,
        isMarkedForDelete: zone.isMarkedForDelete
      };
    } else {
      this.assetService.selectedAsset.locationInformation.zoneRef = new ZoneRef();
    }
  }

  public viewDrawing(): void {
    this.navigationService.navigateToState(RouteConstants.ASSET_DETAILS_DRAWING);
  }
}
