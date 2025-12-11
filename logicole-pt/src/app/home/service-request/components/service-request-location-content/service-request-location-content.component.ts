import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Site} from '../../../real-property/models/site.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {ServiceRequestService} from '../../services/service-request.service';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {ServiceRequest} from '../../../../models/service-request.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';

@Component({
  selector: 'lc-service-request-location-content',
  templateUrl: './service-request-location-content.component.html'
})
export class ServiceRequestLocationContentComponent implements OnInit, OnChanges {

  @Input()
  public serviceRequest: ServiceRequest;
  @Input()
  public isActionButtonsAvailable: boolean;
  @Input()
  public isEditMode: boolean;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public updateLocation: EventEmitter<ServiceRequest> = new EventEmitter<ServiceRequest>();
  @Output()
  public locationValueChanged: EventEmitter<void> = new EventEmitter<void>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('serviceRequestLocationForm')
  public serviceRequestLocationForm: NgForm;

  public isLoadingSites: boolean;
  public siteOptions: Site[] = [];
  public isLoadingFacilities: boolean;
  public facilityOptions: FacilitySummary[] = [];
  public isLoadingRooms: boolean;
  public roomOptions: RoomSummary[] = [];

  public originalServiceRequest: ServiceRequest;

  constructor(private notificationService: NotificationService,
              private serviceRequestService: ServiceRequestService,
              private utilService: UtilService) {
  }

  private static getSiteDisplayName(site: Site | SiteRef): string {
    return `${site.rpsuid} - ${site.name}`;
  }

  private static getFacilityDisplayName(facilitySummary: FacilitySummary | FacilityRef): string {
    return `${facilitySummary.facilityNumber} - ${facilitySummary.name}`;
  }

  private static getRoomDisplayName(room: RoomSummary): string {
    return `${room.roomNumber} - ${room.roomName}`;
  }

  private static getSpaceDisplayName(room: SpaceRef): string {
    return `${room.identifier} - ${room.localName}`;
  }

  public ngOnInit(): void {
    this.loadOptions();
    this.setSelectionDisplayNames();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && changes.serviceRequest) {
      this.setSelectionDisplayNames();
    }
  }

  private loadSiteOptions(): void {
    this.isLoadingSites = true;
    this.siteOptions = [];
    this.serviceRequestService.getAllSites().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingSites = false)
    ).subscribe(sites => {
      this.siteOptions = this.utilService.sortResults(sites.filter(site => site.isRecordActive), 'name', true).map(site => {
        return {
          ...site,
          displayName: ServiceRequestLocationContentComponent.getSiteDisplayName(site)
        };
      });
    });
  }

  private loadFacilityOptions(rpsuid: string): void {
    this.isLoadingFacilities = true;
    this.facilityOptions = [];
    this.roomOptions = [];
    this.serviceRequestService.getActiveFacilitiesBySiteUid(rpsuid).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingFacilities = false)
    ).subscribe(facilities => {
      this.facilityOptions = this.utilService
        .sortResults(facilities, 'name', true)
        .map(facility => {
          return {
            ...facility,
            displayName: ServiceRequestLocationContentComponent.getFacilityDisplayName(facility)
          };
        });
    });
  }

  private loadRoomOptions(facilityId: string): void {
    this.roomOptions = [];
    this.serviceRequestService.getRoomSummariesByFacilityId(facilityId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(roomSummaries => {
      this.roomOptions = roomSummaries.map(room => {
        return {
          ...room,
          displayName: ServiceRequestLocationContentComponent.getRoomDisplayName(room)
        };
      });
    });
  }

  public onSiteSelected(site: Site): void {
    if (site) {
      this.serviceRequest.siteRef['displayName'] = ServiceRequestLocationContentComponent.getSiteDisplayName(site);
      this.serviceRequest.facilityRef = null;
      this.serviceRequest.spaceRefs = [];
      this.loadFacilityOptions(site.rpsuid);
    } else {
      this.facilityOptions = [];
      this.roomOptions = [];
    }
    this.locationValueChanged.emit();
  }

  public onFacilitySelected(facility: FacilitySummary): void {
    if (facility) {
      this.serviceRequest.facilityRef['displayName'] = ServiceRequestLocationContentComponent.getFacilityDisplayName(facility);
      this.serviceRequest.spaceRefs = [];
      this.loadRoomOptions(facility.id);
    } else {
      this.roomOptions = [];
    }
    this.locationValueChanged.emit();
  }

  public onRoomSelected(rooms: RoomSummary[]): void {
    if (rooms) {
      this.serviceRequest.spaceRefs = rooms.map(room => {
        return {
          id: room['id'] || room.id,
          identifier: room['identifier'] || room.roomNumber,
          localName: room['localName'] || room.roomName,
          hashValue: '',
          displayName: room['displayName'] || ServiceRequestLocationContentComponent.getRoomDisplayName(room)
        } as unknown as SpaceRef;
      });
    }
  }

  public onEditLocation(): void {
    this.isEditMode = true;
    this.originalServiceRequest = this.utilService.deepCopy(this.serviceRequest);
    this.setSelectionDisplayNames();
    this.loadFacilityOptions(this.serviceRequest.siteRef.rpsuid);
    this.loadRoomOptions(this.serviceRequest.facilityRef.id);
    this.editTriggered.emit(true);
  }

  public onSaveLocation(): void {
    if (this.serviceRequestLocationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.serviceRequestLocationForm));
      return;
    }
    if (this.isLocationInvalid()) {
      this.notificationService.errorMsg('Either Room or Other Location is required');
      return;
    }
    this.isEditMode = false;
    this.updateLocation.emit(this.serviceRequest);
    this.editTriggered.emit(false);
  }

  public onCancelEditLocation(): void {
    this.isEditMode = false;
    this.serviceRequest = this.originalServiceRequest;
    this.setSelectionDisplayNames();
    this.editTriggered.emit(false);
  }

  private setSelectionDisplayNames(): void {
    if (this.serviceRequest && this.serviceRequest.siteRef) {
      this.serviceRequest.siteRef['displayName'] = ServiceRequestLocationContentComponent.getSiteDisplayName(this.serviceRequest.siteRef);
    }
    if (this.serviceRequest && this.serviceRequest.facilityRef) {
      this.serviceRequest.facilityRef['displayName'] = ServiceRequestLocationContentComponent.getFacilityDisplayName(this.serviceRequest.facilityRef);
    }
    if (this.serviceRequest && this.serviceRequest.spaceRefs) {
      this.serviceRequest.spaceRefs.forEach(spaceRef => {
        spaceRef['displayName'] = ServiceRequestLocationContentComponent.getSpaceDisplayName(spaceRef);
      });
    }
  }

  private loadOptions(): void {
    this.loadSiteOptions();
    if (this.serviceRequest) {
      if (this.serviceRequest.siteRef && this.serviceRequest.siteRef.rpsuid) {
        this.loadFacilityOptions(this.serviceRequest.siteRef.rpsuid);
      }
      if (this.serviceRequest.facilityRef && this.serviceRequest.facilityRef.id) {
        this.loadRoomOptions(this.serviceRequest.facilityRef.id);
      }
    }
  }

  private isLocationInvalid(): boolean {
    return (!this.serviceRequest.spaceRefs || this.serviceRequest.spaceRefs.length === 0) && this.utilService.isStringNullOrEmpty(this.serviceRequest.otherLocation);
  }
}
