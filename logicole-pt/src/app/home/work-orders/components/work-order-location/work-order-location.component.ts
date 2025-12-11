import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Site} from '../../../real-property/models/site.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {Facility} from '../../../real-property/models/facility.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {ElementConstants, RouteConstants} from '../../../../constants';
import {UtilService} from '../../../../services/util.service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {SpaceApiService} from '../../../real-property/services/space-api.service';
import {LoginService, NotificationService, StateNavigationService} from '../../../../services/core';
import {Floor} from '../../../real-property/space/models/floor.model';
import {NgForm} from '@angular/forms';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-location',
  templateUrl: './work-order-location.component.html'
})
export class WorkOrderLocationComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild(NgForm, {static: true})

  public locationForm: NgForm;
  public locationCollapsed: boolean;
  public isLocationEditMode: boolean;
  public isLoadingSites: boolean;
  public siteList: Array<Site> = [];
  public selectedSite: Site;
  public selectedSiteName: string;
  public facilityList: FacilitySummary[];
  public selectedFacility: FacilitySummary;
  public selectedFacilityName: string;
  public isLoadingFacilities: boolean;
  public selectedFloor: Floor;
  public installationName: string;
  public isAllowedToEditLocationElement: boolean;
  public hasDrawing: boolean = false;

  constructor(private workOrderApiService: WorkOrdersApiService,
              private spaceApiService: SpaceApiService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public workOrderService: WorkOrdersService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.setSiteAndFacility();
    this.setInstallation();
    this.updatePermissions();
    this.updateHasDrawing();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.setSiteAndFacility();
      this.setInstallation();
      this.loadSites();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onLocationEdit(): void {
    this.workOrderService.startWorkOrderEdit(this.workOrder);
    this.loadSites();
    if (this.selectedSite) {
      this.loadFacilities(this.selectedSite.rpsuid);
    }
    this.isLocationEditMode = true;
    this.editTriggered.emit(true);
  }

  public onUpdateWorkOrderLocation(): void {
    if (this.isLocationValid()) {
      this.workOrderService.updateWorkOrderLocation().pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder = workOrder;
        this.setSiteAndFacility();
        this.setInstallation();
        this.isLocationEditMode = false;
        this.notificationService.successMsg('Work Order Location saved successfully');
        this.editTriggered.emit(false);
      });
    }
  }

  public onCancelLocationEdit(): void {
    this.workOrderService.cancelWorkOrderEdit();
    this.setSiteAndFacility();
    this.setInstallation();
    this.isLocationEditMode = false;
    this.editTriggered.emit(false);
  }

  private loadSites(): void {
    this.isLoadingSites = true;
    this.siteList = [];
    this.workOrderApiService.getAllSites()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingSites = false))
      .subscribe(sites => {
        this.siteList = this.utilService
          .sortResults(sites.filter(site => site.isRecordActive), 'name', true)
          .map(site => new Site ({...site, displayName: site.rpsuid + ' - ' + site.name}));

        this.selectedSite = this.siteList.find(site => site.id === this.workOrder.siteRef.id);
        this.selectedSiteName = this.selectedSite?.name;

        this.loadFacilities(this.selectedSite.rpsuid);
      });
  }

  private loadFacilities(rpsuid: string): void {
    this.isLoadingFacilities = true;
    this.facilityList = [];
    this.workOrderApiService.getActiveFacilitiesBySiteUid(rpsuid)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingFacilities = false))
      .subscribe(facilities => {
        this.facilityList = this.utilService
          .sortResults(facilities, 'name', true)
          .map(facility => new FacilitySummary({
            ...facility,
            displayName: facility.facilityNumber + ' - ' + facility.name
          }));

        this.selectedFacility = this.facilityList.find(facility => facility.displayName === this.selectedFacilityName);
        if (this.selectedFacility) {
          this.selectedFacilityName = this.selectedFacility?.facilityNumber + ' - ' + this.selectedFacility?.name;
        } else {
          this.selectedFacilityName = '';
        }
      });
  }

  public siteSelected(site: Site): void {
    if (site) {
      this.selectedSite = site;
      this.workOrderService.editWorkOrder.siteRef = new SiteRef({
        id: this.selectedSite.id,
        name: this.selectedSite.name,
        rpsuid: this.selectedSite.rpsuid,
        hashValue: 0
      });
      this.selectedFacilityName = null;
      this.loadFacilities(this.selectedSite.rpsuid);
      this.setInstallation();
    } else {
      this.selectedFacility = null;
      this.selectedFacilityName = null;
      this.facilityList = null;
    }
  }

  public facilitySelected(facility: FacilitySummary): void {
    if (facility) {
      this.selectedFacility = new FacilitySummary(facility);
      this.workOrderService.editWorkOrder.facilityRef = this.getFacilityRef(facility, '');
    }
  }

  private setSiteAndFacility(): void {
    this.selectedSiteName = this.workOrder.siteRef.rpsuid + ' - ' + this.workOrder.siteRef.name;
    this.selectedFacilityName = this.workOrder.facilityRef.facilityNumber + ' - ' + this.workOrder.facilityRef.name;
  }

  private getFacilityRef(facility: FacilitySummary, siteDodaac: string): FacilityRef {
    return new FacilityRef({
      id: facility.id,
      name: facility.name,
      facilityNumber: facility.facilityNumber,
      siteDodaac: siteDodaac,
      hashValue: 0
    })
  }

  private isLocationValid(): boolean {
    if (this.locationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.locationForm));
      return false;
    }
    return true;
  }

  public viewDrawing() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_FACILITY_DRAWINGS, {id: this.workOrder.id});
  }

  private setInstallation() {
    this.workOrderService.getInstallationNameFromSiteId(this.workOrder.siteRef.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(data => {
      this.installationName = data;
    });
  }

  private updatePermissions(): void {
    this.isAllowedToEditLocationElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_LOCATION_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
  }

  private updateHasDrawing(): void {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_DRAWING_VIEW)) {
      this.workOrderService.getWorkOrderFacilityFloorsAndRooms(this.workOrder.id)
        .pipe(
          takeUntil(this.destroy$))
        .subscribe( floorRooms => {
          this.hasDrawing = floorRooms.findIndex(floorRoom => floorRoom.floor?.drawing) >= 0;
        });
    }
  }
}
