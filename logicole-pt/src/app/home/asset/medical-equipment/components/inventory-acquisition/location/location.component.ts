import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {TextValue} from '../../../../../../models/text-value.model';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';
import {MedicalEquipmentApiService} from '../../../services/medical-equipment-api.service';
import {Site} from '../../../../../real-property/models/site.model';
import {FacilityRef} from '../../../../../real-property/models/facility-ref.model';
import {SpaceRef} from '../../../../../real-property/space/models/space-ref.model';
import {AssetLocationInformation} from '../../../../asset-management/models/asset-location-information.model';
import {SiteRef} from '../../../../../real-property/models/site-ref.model';
import {Observable, Subject} from 'rxjs';
import {FacilitySummary} from '../../../../../real-property/models/facility-summary.model';
import {Facility} from '../../../../../real-property/models/facility.model';
import {Room} from '../../../../../real-property/space/models/space.model';
import {NgForm} from '@angular/forms';
import {Floor} from '../../../../../real-property/space/models/floor.model';
import {FloorRef} from '../../../../../real-property/space/models/floor-ref.model';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {SpaceTypeRef} from '../../../../../real-property/space/models/space-type-ref.model';

@Component({
  selector: 'lc-location',
  templateUrl: './location.component.html'
})
export class LocationComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public currentSpaceTypeRef: SpaceTypeRef;
  public equipmentCopy: Asset;
  public facilities: Facility[];
  public floors: Floor[];
  public sites: Site[];
  public spaces: Room[];

  public facilityOptions: TextValue[] = [];
  public floorOptions: TextValue[] = [];
  public siteOptions: TextValue[];
  public spacesOptions: TextValue[] = [];

  public organizationId: string;

  public collapsed: boolean = false;
  public isFacilityDisabled: boolean = true;
  public isFloorsDisabled: boolean = true;
  public isLoadingFacilities: boolean = false;
  public isLoadingFloors: boolean = false;
  public isLoadingSites: boolean = false;
  public isLoadingSpaces: boolean = false;
  public isLocationEditing: boolean = false;
  public isRoomDisabled: boolean = true;
  public isSiteDisabled: boolean = true;

  @ViewChild('editLocationForm') public editLocationForm: NgForm;

  constructor(public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    this.getOrganizationId();
    this.initializeLocationInformation();
    this.isFacilityDisabled = true;
    this.isFloorsDisabled = true;
    this.isRoomDisabled = true;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelLocationEdit() {
    this.isLocationEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;

    if (this.medicalEquipmentService.selectedEquipment.locationInformation && this.medicalEquipmentService.selectedEquipment.locationInformation.installationRef
      && this.medicalEquipmentService.selectedEquipment.locationInformation.installationRef.id) {
      this.isSiteDisabled = false;

      if (this.medicalEquipmentService.selectedEquipment.locationInformation && this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef
        && this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef.rpsuid) {
        this.isFacilityDisabled = false;
        if (this.medicalEquipmentService.selectedEquipment.locationInformation && this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef
          && this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef.id) {
          this.isRoomDisabled = false;
        }
      }
    } else {
      this.isFacilityDisabled = true;
      this.isRoomDisabled = true;
      this.isSiteDisabled = true;
    }
  }

  public onEditLocationInformation() {
    this.initializeLocationInformation();
    this.isLocationEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);

    this.loadSitesForOrganization(this.organizationId);
    this.isSiteDisabled = false;
    if (this.medicalEquipmentService.selectedEquipment.locationInformation && this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef
      && this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef.rpsuid) {
      this.loadFacilitiesForSiteUid(this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef.rpsuid);
      this.isFacilityDisabled = false;
      if (this.medicalEquipmentService.selectedEquipment.locationInformation && this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef
        && this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef.id) {
        this.loadFloorsByFacility(this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef.id);
        this.isFloorsDisabled = false;
        if (this.medicalEquipmentService.selectedEquipment.locationInformation && this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef
          && this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef.id) {
          this.loadSpacesByFloor(this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef.id);
          this.isRoomDisabled = false;
        }
      }
    } else {
      this.isFacilityDisabled = true;
      this.isFloorsDisabled = true;
      this.isRoomDisabled = true;
    }
  }

  public onFacilityRefChange(facility: TextValue): void {
    if (facility && facility.value) {
      this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef = new FloorRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef = this.findFacilityRef(facility.value);
      this.loadFloorsByFacility(facility.value);
      this.isFloorsDisabled = false;
      this.isRoomDisabled = true;
    } else {
      this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef = new FloorRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
      this.isFloorsDisabled = true;
      this.isRoomDisabled = true;
    }
  }

  public onFloorRefChange(floor: TextValue) {
    if (floor && floor.value) {
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef = this.findFloorRef(floor.value);
      this.loadSpacesByFloor(floor.value);
      this.isRoomDisabled = false;
    } else {
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
      this.isRoomDisabled = true;
    }
  }

  public onSaveLocationInformation() {
    if (this.editLocationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editLocationForm));
    } else {
        this.medicalEquipmentService.saveLocationInformation(this.medicalEquipmentService.selectedEquipment.id, this.medicalEquipmentService.selectedEquipment.locationInformation)
          .pipe(takeUntil(this.destroy$)).subscribe((asset: Asset) => {
          this.medicalEquipmentService.selectedEquipment = asset;
          this.notificationService.successMsg('Location information saved');
          this.isLocationEditing = false;
          this.medicalEquipmentService.editingAnyComponent = false;
        });
      }
  }

  public onSiteChange(siteData: TextValue) {
    if (siteData) {
      this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef = this.findInstallationSiteRef(siteData.value);
      this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef = new FacilityRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef = new FloorRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
      this.loadFacilitiesForSiteUid(siteData.value);
      this.isFacilityDisabled = false;
      this.isFloorsDisabled = true;
      this.isRoomDisabled = true;
    } else {
      this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef = new FacilityRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef = new FloorRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
      this.medicalEquipmentService.selectedEquipment.locationInformation.otherLocation = null;
      this.isFacilityDisabled = true;
      this.isFloorsDisabled = true;
      this.isRoomDisabled = true;
    }
  }

  public onSpacesRefChange(spaceData: TextValue): void {
    if (spaceData){
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = this.findSpaceRef(spaceData.value);
    } else {
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
    }
  }

  private findFacilityRef(id: string): FacilityRef {
    const facilityRef: FacilityRef = new FacilityRef();
    if (id) {
      const facility: Facility = this.facilities.find(x => x.id === id);
      facilityRef.id = facility.id;
      facilityRef.facilityNumber = facility.facilityNumber;
      facilityRef.name = facility.name;
      facilityRef.siteDodaac = facility.siteDodaac;
    }
    return facilityRef;
  }

  private findFloorRef(id: string): FloorRef {
    const floorRef: FloorRef = new FloorRef();

    if (id) {
      const floor: Floor = this.floors.find(x => x.id === id);
      floorRef.id = floor.id;
      floorRef.identifier = floor.identifier;
      floorRef.name = floor.name;
    }

    return floorRef;
  }

  private findFloorIdForSpace(id: string): string {
    let floorId: string = '';

    if (id) {
      const space = this.spaces.find(x => x.id === id);
      floorId = space.floorRef.id;
    }

    return floorId;
  }

  private findInstallationSiteRef(rpsuid: string): SiteRef {
    const installationSiteRef: SiteRef = new SiteRef();
    if (rpsuid) {
      const site: Site = this.sites.find(x => x.rpsuid === rpsuid);
      installationSiteRef.id = site.id;
      installationSiteRef.name = site.name;
      installationSiteRef.rpsuid = site.rpsuid;
    }
    return installationSiteRef;
  }

  private findSpaceRef(id: string): SpaceRef {
    const spaceRef: SpaceRef = new SpaceRef();
    if (id) {
      const space = this.spaces.find(x => x.id === id);
      spaceRef.id = id;
      spaceRef.identifier = space.identifier;
      spaceRef.localName = space.localName;
      this.currentSpaceTypeRef = space.currentSpaceTypeRef;
    }
    return spaceRef;
  }

  private getFacilitiesBySiteUid(siteId: string): Observable<Array<FacilitySummary>> {
    return this.medicalEquipmentApiService.getFacilitiesBySiteUid(siteId);
  }

  private getFloorsByFacilityId(facilityId: string): Observable<Array<Floor>> {
    return this.medicalEquipmentApiService.getFloorsByFacilityId(facilityId);
  }

  private getOrganizationId() {
    this.organizationId = this.medicalEquipmentService.selectedEquipment.managedByNodeRef.id;
  }

  private getSitesForOrganization(organizationId: string): Observable<Array<SiteRef>> {
    return this.medicalEquipmentApiService.getSitesForOrganization(organizationId);
  }

  private getSpacesByFloorId(floorId: string): Observable<Array<Room>> {
    return this.medicalEquipmentApiService.getSpacesByFloorId(floorId);
  }

  private initializeLocationInformation(): void {
    if (!this.medicalEquipmentService.selectedEquipment.locationInformation) {
      this.medicalEquipmentService.selectedEquipment.locationInformation = new AssetLocationInformation();
    }
    if (!this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef) {
      this.medicalEquipmentService.selectedEquipment.locationInformation.facilityRef = new FacilityRef();
    }
    if (!this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef) {
      this.medicalEquipmentService.selectedEquipment.locationInformation.floorRef = new FloorRef();
    }
    if (!this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef) {
      this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef = new SiteRef();
    }
    if (!this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef) {
      this.medicalEquipmentService.selectedEquipment.locationInformation.spaceRef = new SpaceRef();
    }
  }

  private loadFacilitiesForSiteUid(rpsuid: string) {
    this.isLoadingFacilities = true;
    this.getFacilitiesBySiteUid(rpsuid).subscribe((facilities: FacilitySummary[]) => {
      if (facilities) {
        this.facilities = this.utilService.sortByName(facilities, 'facilityNumber');
        this.facilityOptions = this.facilities.map(facility => {
          return {
            text: facility.facilityNumber + ' - ' + facility.name,
            value: facility.id
          };
        });
      }
      this.isLoadingFacilities = false;
    });
  }
  private loadFloorsByFacility(facilityId: string) {
    this.isLoadingFloors = true;
    if (!this.utilService.isStringNullOrEmpty(facilityId)) {
      this.getFloorsByFacilityId(facilityId)
        .subscribe((floors: Floor[]) => {
          if (floors) {
            this.floors = this.utilService.sortByName(floors, 'name');
            this.floorOptions = this.floors.map(floor => {
              return {
                text: floor.name,
                value: floor.id
              };
            });
          }
          this.isLoadingFloors = false;
        });
    } else {
      this.floorOptions = [];
    }
  }

  private loadSpacesByFloor(floorId: string) {
    this.isLoadingSpaces = true;
    if (!this.utilService.isStringNullOrEmpty(floorId)) {
      this.getSpacesByFloorId(floorId)
        .subscribe((rooms: Room[]) => {
          if (rooms) {
            this.spaces = rooms.filter(room => room.isRecordActive);
            this.spaces = this.utilService.sortByName(this.spaces, 'identifier');
            this.spacesOptions = this.spaces.map(room => {
              return {
                text: room.identifier + ' - ' + room.localName,
                value: room.id
              };
            });
          }
          this.isLoadingSpaces = false;
        });
    } else {
      this.spacesOptions = [];
    }
  }


  private loadSitesForOrganization(organizationId: string): void {
    this.isLoadingSites = true;
    this.getSitesForOrganization(organizationId).subscribe(sites => {
      if (sites) {
        this.sites = this.utilService.sortByName(sites, 'rpsuid');
        this.siteOptions = this.sites.map(site => {
          return {
            text: site.rpsuid + ' - ' + site.name,
            value: site.rpsuid
          };
        });
        if (this.siteOptions.length === 1) {
          this.medicalEquipmentService.selectedEquipment.locationInformation.installationSiteRef.rpsuid = this.siteOptions[0].value;
          this.onSiteChange(this.siteOptions[0]);
        }
      }
      this.isLoadingSites = false;
    });
  }
}
