import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {ServiceRequestService} from '../../services/service-request.service';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {ServiceRequestDetailsContentComponent} from '../../components/service-request-details-content/service-request-details-content.component';
import {ServiceRequestLocationContentComponent} from '../../components/service-request-location-content/service-request-location-content.component';
import {ServiceRequest} from '../../../../models/service-request.model';
import {Transition} from '@uirouter/core';
import {ServiceRequestEquipmentContentComponent} from '../../components/service-request-equipment-content/service-request-equipment-content.component';
import {Attachment} from '@lc-app-models';
import {AssetSummary} from '../../../asset/asset-management/models/asset-summary.model';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';

@Component({
  selector: 'lc-service-request-new',
  templateUrl: './service-request-new.component.html'
})
export class ServiceRequestNewComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public serviceRequest: ServiceRequest;

  @ViewChild(ServiceRequestDetailsContentComponent)
  public serviceRequestDetailsContentComponent: ServiceRequestDetailsContentComponent;
  @ViewChild(ServiceRequestLocationContentComponent)
  public serviceRequestLocationContentComponent: ServiceRequestLocationContentComponent;
  @ViewChild(ServiceRequestEquipmentContentComponent)
  public serviceRequestEquipmentContentComponent: ServiceRequestEquipmentContentComponent;

  public EQUIPMENT_TAB: string = 'equipment';
  public ATTACHMENTS_TAB: string = 'attachments';
  public activeTab: string = this.EQUIPMENT_TAB;

  private createComplete: boolean;
  private attachmentIdsToRemove: string[] = [];

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              public serviceRequestService: ServiceRequestService,
              private transition: Transition) {
  }

  public ngOnInit(): void {
    const params = this.transition.params();
    if (params && params.cloneFromId) {
      this.serviceRequest = this.serviceRequestService.clonedServiceRequest;
    } else {
      this.serviceRequest = this.serviceRequestService.startNewServiceRequest();
    }
  }

  public ngOnDestroy(): void {
    if (!this.createComplete) {
      this.cleanUpAttachments();
    } else {
      this.updateDestroy();
    }
  }

  private updateDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cleanUpAttachments(): void {
    this.serviceRequest.attachments.map(attachment => attachment.fileRef.fileId).forEach(fileId => this.attachmentIdsToRemove.push(fileId));
    if (this.attachmentIdsToRemove.length) {
      this.serviceRequestService.removeAttachments(this.attachmentIdsToRemove).pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => this.updateDestroy());
    }
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onCreateServiceRequest(): void {
    if (this.serviceRequestDetailsContentComponent.serviceRequestDetailsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.serviceRequestDetailsContentComponent.serviceRequestDetailsForm));
      return;
    }
    if (this.serviceRequestLocationContentComponent.serviceRequestLocationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.serviceRequestLocationContentComponent.serviceRequestLocationForm));
      return;
    }

    this.serviceRequestService.createServiceRequest(this.serviceRequest).pipe(
      takeUntil(this.destroy$)
    ).subscribe(serviceRequest => {
      this.createComplete = true;
      this.serviceRequestService.currentServiceRequest = serviceRequest;
      this.notificationService.successMsg('Service Request created successfully');
      this.navigationService.navigateToState(RouteConstants.SERVICE_REQUEST_DETAILS);
    });
  }

  public refreshAvailableAssets(): void {
    this.serviceRequestEquipmentContentComponent.loadAvailableAssets();
  }

  public saveAttachment(attachment: Attachment): void {
    const attachmentIndex = this.serviceRequest.attachments.findIndex(a => a.fileRef.fileId === attachment.fileRef.fileId);
    this.serviceRequest.attachments[attachmentIndex] = attachment;
    this.notificationService.successMsg('Attachment saved successfully');
  }

  public addAttachment(attachment: Attachment): void {
    this.serviceRequest.attachments.push(attachment);
    this.notificationService.successMsg('Attachment saved successfully');
  }

  public removeAttachment(attachmentId: string): void {
    this.attachmentIdsToRemove.push(attachmentId);
  }

  public equipmentSelected(assetSummaries: AssetSummary[]): void {
    this.serviceRequest.assetRefs = assetSummaries.map(assetSummary => assetSummary.assetRef);
    const roomNumbers = assetSummaries.map(assetSummaries => assetSummaries.roomNumber);
    this.setSelectedRooms(roomNumbers);
    const otherLocations = assetSummaries.map(assetSummary => assetSummary.otherLocation);
    this.setOtherLocation(otherLocations);
  }

  private setSelectedRooms(roomNumbers: string[]): void {
    const numbers = roomNumbers || [];
    this.serviceRequest.spaceRefs = [];
    let selectedRooms: RoomSummary[];
    selectedRooms = this.serviceRequestLocationContentComponent.roomOptions.filter(roomOption => numbers.includes(roomOption.roomNumber));
    selectedRooms.forEach(roomSummary => this.addRoomToCurrentServiceRequest(roomSummary));
  }

  private setOtherLocation(otherLocations: string[]): void {
    if (otherLocations && otherLocations.length) {
      const nonNullOtherLocations = otherLocations.filter(value => !!value);
      if (nonNullOtherLocations.length) {
        this.serviceRequest.otherLocation = nonNullOtherLocations.reduce((accum, currVal) => accum + ', ' + currVal);
      }
    } else {
      this.serviceRequest.otherLocation = null;
    }
  }

  public addRoomToCurrentServiceRequest(roomSummary: RoomSummary): void {
    if (!this.isRoomInList(roomSummary, this.serviceRequest.spaceRefs)) {
      this.serviceRequest.spaceRefs.push(this.mapRoomSummaryToSpaceRef(roomSummary)); // is this going into rooms ??
    }
  }

  public mapRoomSummaryToSpaceRef(room: RoomSummary) {
    const ref: SpaceRef = new SpaceRef(); // crank
    ref.id = room.id;
    ref.identifier = room.roomNumber;
    ref.localName = room.roomName;
    ref['displayName'] = room.roomNumber + ' - ' + room.roomName;
    return ref;
  }

  public isRoomInList(roomSummaryToFind: RoomSummary, roomSummaries: RoomSummary[] | SpaceRef[]): boolean {
    return (roomSummaries || []).findIndex(roomSummary => roomSummary.id === roomSummaryToFind.id) > -1;
  }
}
