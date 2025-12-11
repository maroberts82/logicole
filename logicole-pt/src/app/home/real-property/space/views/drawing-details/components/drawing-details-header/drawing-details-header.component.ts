import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {DrawingService} from 'app/home/real-property/services/drawing.service';
import {FacilityService} from 'app/home/real-property/services/facility.service';
import {Facility} from 'app/home/real-property/models/facility.model';
import {FacilityApiService} from 'app/home/real-property/services/facility-api.service';
import {PermissionService} from 'app/services/permission.service';
import {InstallationSiteApiService} from 'app/home/real-property/services/installation-site-api.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {InstallationSiteService} from 'app/home/real-property/services/installation-site.service';
import {Floor} from 'app/home/real-property/space/models/floor.model';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';

@Component({
  selector: 'lc-drawing-details-header',
  templateUrl: './drawing-details-header.component.html'
})
export class DrawingDetailsHeaderComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public newDrawing: boolean = false;

  public drawingHeaderEdit: Floor = new Floor();
  public userCanEditHeader: boolean = true;

  public userIsEditingData: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public drawingService: DrawingService,
              public floorPlanApiService: FloorPlanApiService,
              public floorService: FloorService,
              public facilityService: FacilityService,
              public facilityApiService: FacilityApiService,
              public spaceApiService: SpaceApiService,
              public permissionService: PermissionService,
              public installationSiteApiService: InstallationSiteApiService,
              public stateNavigationService: StateNavigationService,
              public installationSiteService: InstallationSiteService,
              public notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.initialize();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    this.initialize();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getHeaderText(): string {
    let headerText: string = 'Drawing Details';
    if (this.floorService && this.floorService.selectedFloor && this.floorService.selectedFloor.drawingName) {
      headerText = this.floorService.selectedFloor.drawingName;
    }
    return headerText;
  }

  public onEditDrawingHeaderClicked(): void {
    this.drawingHeaderEdit = new Floor(this.floorService.selectedFloor);
    this.userIsEditingData = true;
  }

  public showEditButton(): boolean {
    return this.userCanEditHeader && !this.userIsEditingData;
  }

  public showCancelButton(): boolean {
    return this.userCanEditHeader && this.userIsEditingData;
  }

  public showSaveButton(): boolean {
    return this.userCanEditHeader && this.userIsEditingData;
  }

  public onCancelEditDrawingHeaderClicked(): void {
    this.userIsEditingData = false;
  }

  public onSaveClicked(): void {
    this.userIsEditingData = false;
    this.floorPlanApiService.updateDrawingName(this.drawingHeaderEdit.id, this.drawingHeaderEdit.drawingName)
      .pipe(takeUntil(this.destroy$))
      .subscribe((floor) => {
        if (floor) {
          this.drawingHeaderEdit = new Floor(floor);
          this.floorService.selectedFloor = new Floor(floor);
          this.drawingService.refreshDrawingManagement$.next(true);
          this.notificationService.successMsg('Drawing was updated successfully');
        } else {
          this.notificationService.errorMsg('An error occurred while updating the drawing');
        }
      });
  }

  public goToInstallationDetails(): void {
    this.installationSiteApiService.getInstallationById(this.drawingService.selectedDrawingSummary.installationId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(installation => {
        this.installationSiteService.currentInstallation = installation;
        this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
      });
  }

  public goToSiteDetails(): void {
    this.installationSiteApiService.getSiteById(this.drawingService.selectedDrawingSummary.siteRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(site => {
        this.installationSiteService.currentSite = site;
        this.facilityService.defaultSelectedSiteOnFacilityManagementView = site;
        this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
      });
  }

  public goToFacilityDetails(): void {
    this.installationSiteApiService.getSiteById(this.drawingService.selectedDrawingSummary.siteRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(site => {
        this.facilityService.selectedSiteOnFacilityManagementView = site;

        this.facilityApiService.getFacilityById(this.drawingService.selectedDrawingSummary.facilityRef.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(facility => {
            this.facilityService.setSelectedFacility(facility);
            this.facilityService.determineRetrievedCategoryCode(this.facilityService.selectedFacility.categoryCodeId);
            this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityService.selectedFacility.rpaDesignCategoryId);
            this.facilityService.selectActiveFacility(new Facility(facility));
            // this.facilityService.navigatingFromSpaceDetails = false;
            // this.facilityService.setFacilityRoomRecordsTabActive();
            this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_VIEW); // Facility Details page
          });
      });
  }

  public showReadOnlyView(): boolean {
    let showReadOnlyView: boolean = true;
    if (this.newDrawing) {
      showReadOnlyView = false;
    } else if (this.userCanEditHeader && this.userIsEditingData) {
      showReadOnlyView = false;
    }
    return showReadOnlyView;
  }

  public getInstallationName(): string {
    let installationName: string = '';
    if (this.drawingService && this.drawingService.selectedDrawingSummary) {
      installationName = this.drawingService.selectedDrawingSummary.installationName;
    }
    return installationName;
  }

  public getSiteName(): string {
    let siteName: string = '';
    if (this.drawingService && this.drawingService.selectedDrawingSummary) {
      siteName = this.drawingService.selectedDrawingSummary.siteRef.name;
    }
    return siteName;
  }

  public getFacilityName(): string {
    let facilityName = '';
    if (this.drawingService && this.drawingService.selectedDrawingSummary) {
      facilityName = this.drawingService.selectedDrawingSummary.facilityRef.name;
    }
    return facilityName;
  }

  public getFloorName(): string {
    let floorName: string = '';
    if (this.drawingService && this.drawingService.selectedDrawingSummary) {
      floorName = this.drawingService.selectedDrawingSummary.floorRef.name;
    }
    return floorName;
  }

  public getDrawingName(): string {
    let drawingName: string = '';
    if (this.drawingService && this.drawingService.selectedDrawingSummary) {
      drawingName = this.drawingService.selectedDrawingSummary.drawingName;
    }
    return drawingName;
  }

  public getDrawingDescription(): string {
    let description: string = '';
    if (this.drawingService && this.drawingService.selectedDrawingSummary) {
      description = this.drawingService.selectedDrawingSummary.drawingDescription;
    }
    return description;
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public initialize(): void {
    this.drawingHeaderEdit = new Floor();
    this.userIsEditingData = false;
    this.userCanEditHeader = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_DRAWING_HEADER_UPDATE);
    if (this.floorService.selectedFloor) {
      this.drawingHeaderEdit = new Floor(this.floorService.selectedFloor);
    } else {
      this.drawingHeaderEdit = new Floor();
    }
    this.scrollToTop();
  }
}
