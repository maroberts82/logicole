import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {Site} from '../../../real-property/models/site.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {UtilService} from '../../../../services/util.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {PermissionService} from '../../../../services/permission.service';
import {NgForm} from '@angular/forms';
import {AssetSummary} from '../../../asset/asset-management/models/asset-summary.model';

@Component({
  selector: 'lc-work-order-new',
  templateUrl: './work-order-new.component.html'
})
export class WorkOrderNewComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('newWorkOrderForm')
  public newWorkOrderForm: NgForm;

  public installationName: string;

  public isLoadingSites: boolean = false;
  public siteOptions: Site[] = [];
  public selectedSite: Site;

  public facilityDisabled: boolean = true;
  public isLoadingFacilities: boolean;
  public facilityOptions: FacilitySummary[] = [];
  public selectedFacility: FacilitySummary;

  public roomDisabled: boolean = true;
  public isLoadingRooms: boolean = false;
  public roomOptions: RoomSummary[] = [];
  public selectedRooms: RoomSummary[] = [];

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private workOrderApiService: WorkOrdersApiService,
              public workOrderService: WorkOrdersService) {
  }

  public ngOnInit(): void {
    this.loadSiteOptions();
    this.workOrderService.loadPriorityGroupOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.workOrderService.preSelectRoutinePriorityGroup();
    });
    this.workOrderService.loadSeverityOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.workOrderService.loadClassificationOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.workOrderService.loadWorkOrderTypeOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancel(): void {
    this.workOrderService.cancelNewWorkOrder();
    this.navigationService.back();
  }

  public onCreateWorkOrder(): void {
    if (this.newWorkOrderForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newWorkOrderForm));
      return;
    } else if (this.utilService.isArrayNullOrEmpty(this.workOrderService.editWorkOrder.spaceRefs) && this.utilService.isStringNullOrEmpty(this.workOrderService.editWorkOrder.otherLocation)) {
      this.notificationService.errorMsg('You must have at least one Room selected or enter a value for Other Location');
      return;
    }
    this.workOrderService.newWorkOrderInProgress = true;
    this.workOrderService.createWorkOrder().pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: response.id});
        this.notificationService.successMsg('Work Order created successfully');
        this.workOrderService.newWorkOrderInProgress = false;
      },
      () => {
        this.notificationService.errorMsg('Work order could not be created');
        this.workOrderService.newWorkOrderInProgress = false;
      }
    );
  }

  public onSiteSelected(site: Site): void {
    this.selectedSite = site;
    if (site) {
      this.workOrderService.editWorkOrder.siteRef = new SiteRef();
      this.workOrderService.editWorkOrder.siteRef.name = this.selectedSite.name;
      this.workOrderService.editWorkOrder.siteRef.id = this.selectedSite.id;
      this.workOrderService.editWorkOrder.siteRef.rpsuid = this.selectedSite.rpsuid;
      this.loadFacilityOptions(site.rpsuid);
      this.loadInstallation(site);
      this.facilityDisabled = false;
      this.roomDisabled = true;
    } else {
      this.workOrderService.editWorkOrder.facilityRef = null;
      this.installationName = null;
      this.selectedFacility = null;
      this.facilityOptions = [];
      this.selectedRooms = [];
      this.roomOptions = [];
      this.facilityDisabled = true;
      this.roomDisabled = true;
    }
  }

  public onFacilitySelected(facility: FacilitySummary): void {
    this.selectedFacility = facility;
    if (facility) {
      this.workOrderService.editWorkOrder.facilityRef = new FacilityRef();
      this.workOrderService.editWorkOrder.facilityRef.id = this.selectedFacility.id;
      this.workOrderService.editWorkOrder.facilityRef.facilityNumber = this.selectedFacility.facilityNumber;
      this.workOrderService.editWorkOrder.facilityRef.name = this.selectedFacility.name;
      this.workOrderService.editWorkOrder.facilityRef.siteDodaac = this.selectedFacility.siteRef.rpsuid;
      this.loadRooms(facility.id);
      this.roomDisabled = false;
    } else {
      this.workOrderService.editWorkOrder.facilityRef = null;
      this.selectedRooms = [];
      this.roomOptions = [];
      this.roomDisabled = true;
    }
  }

  public onRoomsSelected(): void {
    this.workOrderService.editWorkOrder.spaceRefs = [];
    this.selectedRooms.forEach(roomSummary => this.workOrderService.addRoomToEditWorkOrder(roomSummary));
  }

  private loadSiteOptions(): void {
    this.isLoadingSites = true;
    this.siteOptions = [];
    this.workOrderApiService.getAllSites().pipe(
      takeUntil(this.destroy$)
    ).subscribe(sites => {
      if (!this.utilService.isArrayNullOrEmpty(sites)) {
        this.siteOptions = this.utilService
          .sortResults(sites.filter(site => site.isRecordActive), 'name', true)
          .map(site => new Site({...site, displayName: site.rpsuid + ' - ' + site.name}));
      }
      this.isLoadingSites = false;
    });
  }

  private loadFacilityOptions(rpsuid: string): void {
    this.isLoadingFacilities = true;
    this.facilityOptions = [];
    this.selectedFacility = null;
    this.roomDisabled = true;
    this.resetWorkOrderSpaces();
    this.workOrderApiService.getActiveFacilitiesBySiteUid(rpsuid)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingFacilities = false))
      .subscribe(facilities => {
        this.facilityOptions = this.utilService
          .sortResults(facilities, 'name', true)
          .map(facility => new FacilitySummary({
            ...facility,
            displayName: facility.facilityNumber + ' - ' + facility.name
          }));
      });
  }

  private loadRooms(facilityId: string): void {
    this.isLoadingRooms = true;
    this.selectedRooms = [];
    this.roomOptions = [];

    if (!this.utilService.isStringNullOrEmpty(facilityId)) {
      this.workOrderService.getRoomSummariesByFacilityId(facilityId)
        .pipe(
          map(room => this.addRoomSummariesDropdownText(room)),
          takeUntil(this.destroy$),
          finalize(() => this.isLoadingRooms = false))
        .subscribe(rooms => {
          if (!this.utilService.isArrayNullOrEmpty(rooms)) {
            this.roomOptions = this.utilService.sortResults(rooms, 'roomDropdownText', true);
          }
      });
    } else {
      this.isLoadingRooms = false;
    }
  }

  private resetWorkOrderSpaces(): void {
    this.workOrderService.editWorkOrder.spaceRefs = [];
  }

  private loadInstallation(site: Site) {
    this.installationName = site.installationRef.name;
  }

  public equipmentSelected(assetSummaries: AssetSummary[]): void {
    this.workOrderService.editWorkOrder.assetRefs = assetSummaries.map(assetSummary => assetSummary.assetRef);
    const roomNumbers = assetSummaries.map(assetSummaries => assetSummaries.roomNumber);
    this.setSelectedRooms(roomNumbers);
    const otherLocations = assetSummaries.map(assetSummary => assetSummary.otherLocation);
    this.setOtherLocation(otherLocations);
  }

  private setSelectedRooms(roomNumbers: string[]): void {
    const numbers = roomNumbers || [];
    this.workOrderService.editWorkOrder.spaceRefs = [];
    this.selectedRooms = this.roomOptions.filter(roomOption => numbers.includes(roomOption.roomNumber));
    this.selectedRooms.forEach(roomSummary => this.workOrderService.addRoomToEditWorkOrder(roomSummary));
  }

  private setOtherLocation(otherLocations: string[]): void {
    if (otherLocations && otherLocations.length) {
      const nonNullOtherLocations = otherLocations.filter(value => !!value);
      if (nonNullOtherLocations.length) {
        this.workOrderService.editWorkOrder.otherLocation = nonNullOtherLocations.reduce((accum, currVal) => accum + ', ' + currVal);
      }
    } else {
      this.workOrderService.editWorkOrder.otherLocation = null;
    }
  }

  private addRoomSummariesDropdownText(roomSummaries: RoomSummary[]): RoomSummary[] {
    const updatedRoomSummaries: RoomSummary[] = [];
    if ((roomSummaries?.length || 0) > 0) {
      roomSummaries.forEach(room => {
        room.roomDropdownText = room.roomNumber + ' -- ' + room.roomName + ' -- ' + room.roomType;
        updatedRoomSummaries.push(room);
      });
    }
    return updatedRoomSummaries;
  }
}
