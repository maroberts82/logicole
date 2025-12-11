import {Component, ElementRef, Input, OnDestroy, OnInit, Renderer2, ViewChild} from '@angular/core';
import {FacilityService} from '../../../services/facility.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {FacilityHeader} from '../../../models/facility-header.model';
import {Site} from '../../../models/site.model';
import {RpaOperationalStatusRef} from '../../../models/rpa-operational-status-ref.model';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {UtilService} from '../../../../../services/util.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {MessageBoxConfiguration, Organization} from '@lc-app-models';
import {ButtonTypeEnum, LcMessageBox2Component, LcMessageBoxComponent} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {Installation} from '../../../models/installation.model';
import {FacilityCoreComponent} from '../../components/facility-core/facility-core.component';
import {FacilitySpaceComponent} from '../../components/facility-space/facility-space.component';
import {FacilityAdditionalComponent} from '../../components/facility-core/facility-additional/facility-additional.component';
import {DatePipe} from '@angular/common';
import {RpaInterestTypeRef} from '../../../models/rpa-interest-type-ref.model';
import {SpaceService} from 'app/home/real-property/services/space.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {FloorService} from '../../../services/floor.service';
import {Facility} from '../../../models/facility.model';
import {FacilityApiService} from '../../../services/facility-api.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {Transition} from '@uirouter/core';
import {FacilityChildrenStatus} from '../../../models/facility-children-status.model';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {WindowService} from '../../../../../services/window.service';

@Component({
  selector: 'lc-facility-details',
  templateUrl: 'facility-details.component.html'
})
export class FacilityDetailsComponent implements OnInit, OnDestroy {

  @Input() public newFacility: boolean = false;

  @ViewChild('facilityCore') public facilityCore: FacilityCoreComponent;
  @ViewChild('facilitySpace') public facilitySpace: FacilitySpaceComponent;
  @ViewChild('facilityAdditional') public facilityAdditional: FacilityAdditionalComponent;

  @ViewChild('confirmActiveChangeYesNoBox', {static: true}) public confirmActiveChangeYesNoBox: LcMessageBox2Component;
  @ViewChild('confirmActiveChangeCloseBox', {static: true}) public confirmActiveChangeCloseBox: LcMessageBox2Component;
  @ViewChild('confirmActiveChangeCascadeBox', {static: true}) public confirmActiveChangeCascadeBox: LcMessageBox2Component;

  public isFacilityHeaderEditable: boolean = false;
  public facilityHeaderEdit: FacilityHeader;

  public sites: Site[] = [];
  public loadingSites: boolean;
  public siteList: any[] = [];
  public selectedSiteString: string;
  public selectedSite: Site = null;
  public selectedSiteEdit: Site = null;
  public selectedSiteDodaac: string = '';

  public rpaInterestTypeRefs: RpaInterestTypeRef[] = [];
  public loadingRpaInterestTypeRefs: boolean = false;
  public operationalStatusRefs: RpaOperationalStatusRef[] = [];
  public loadingOperationalStatusRefs: boolean;
  public loadingInstallationForSite: boolean = false;
  public loadingChildCounts: boolean = false;
  public savingStatus: boolean = false;
  public selectedInstall: Installation;
  public maxDate: Date = new Date();
  public selectedInstallEdit: Installation;
  private installFetch: string;

  public canEditStatusFlag: boolean = false;
  public canEditResponsibleOrganizationFlag: boolean = false;
  public checkingFacilityRpuid: boolean = false;
  public rpuidCheckSuccess: string = '';
  public rpuidCheckFailure: string = '';

  public facilityChildrenStatuses: FacilityChildrenStatus[] = [];
  public totalChildrenByStatus: number = 0;

  public showBackButtonState: boolean = true;
  public isLoading: boolean = false;
  public currentPage: number = 1;

  public confirmActiveChangeYesNoBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'medium',
    allowBackdropClickToClose: false
  };

  public confirmActiveChangeCloseBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    modalSize: 'large',
    allowBackdropClickToClose: false
  };

  public confirmActiveChangeCascadeBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoCascadeButtons',
    modalSize: 'large',
    allowBackdropClickToClose: false
  };

  @ViewChild('confirmFloorStatusUpdateBox', {static: true}) public confirmFloorStatusUpdateBox: LcMessageBoxComponent;

  public readonly updateFacilityHeaderPermission: string = ElementConstants.REAL_PROPERTY_FACILITY_HEADER_UPDATE;

  private searchFacilityId: string;
  private searchShowFloorTab: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private datePipe: DatePipe,
              private facilityApiService: FacilityApiService,
              public facilityService: FacilityService,
              public floorService: FloorService,
              private installationSiteApiService: InstallationSiteApiService,
              private installationSiteService: InstallationSiteService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService,
              private spaceService: SpaceService,
              private transition: Transition,
              public utilService: UtilService,
              private renderer: Renderer2,
              private windowService: WindowService,
              private organizationService: OrganizationService) {

  }

  public ngOnInit() {
    this.organizationService.orgToFind = '';
    this.organizationService.orgsFound = new Array<Organization>();
    if (this.transition.params()) {
      this.searchFacilityId = this.transition.params().searchFacilityId;
      this.searchShowFloorTab = this.transition.params().searchShowFloorTab;
      this.floorService.selectedFloorId = this.transition.params().searchFloorId;

      if (this.searchFacilityId) {
        this.loadCrossModuleData();
      } else {
        this.loadData();
      }

      this.searchFacilityId = '';
      this.searchShowFloorTab = false;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onOrgFound($event) {
    const orgFoundId = $event;
    if (orgFoundId) {
      this.organizationService.getOrganization(orgFoundId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(org => {
          this.facilityHeaderEdit.managedByNodeRef.name = org.name;
          this.facilityHeaderEdit.managedByNodeRef.organizationIdentifier = org.organizationIdentifier;
          this.facilityHeaderEdit.managedByNodeRef.id = org.id;
          this.facilityHeaderEdit.managedByNodeRef.ancestry = org.ancestry;
        });
    }
  }

  private loadData() {
    this.loadSites();
    this.loadRpaInterestTypeRefs();
    this.loadOperationalStatusRefs();
    if (this.newFacility) {
      // you arrive here when the user clicks New Facility button
      this.selectedSite = new Site();
      this.facilityHeaderEdit = new FacilityHeader();
      // default active to true
      this.facilityHeaderEdit.isFacilityActive = true;
    } else {
      // you arrive here when the user selects a Facility from Facility Management or Site Details
      this.selectedSite = this.facilityService.selectedSiteOnFacilityManagementView;
      this.facilityHeaderEdit = new FacilityHeader(this.facilityService.selectedFacility);
      this.canEditStatusFlag = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_STATUS_EDIT);
      this.canEditResponsibleOrganizationFlag = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_RESPONSIBLE_ORGANIZATION_UPDATE);
      this.loadInstallationForSite('selectedInstall', this.facilityService.selectedSiteOnFacilityManagementView);
    }
    this.facilityService.setLeaseTab();
    this.facilityService.setshowRPFuncRelatedTab();
    if (this.facilityService.navigatingToSpecificTab) {
      this.facilityService.navigatingToSpecificTab = false;
    } else {
      this.facilityService.setFacilityActiveTab('facility');
    }
    this.windowService.scrollToTop();
  }

  public goToInstallationDetails() {
    this.installationSiteService.currentInstallation = this.selectedInstall;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
  }

  public goToSiteDetails() {
    this.installationSiteService.currentSite = this.selectedSite;
    this.facilityService.defaultSelectedSiteOnFacilityManagementView = this.selectedSite;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
    if (this.newFacility) {
      this.facilityHeaderEdit = new FacilityHeader();
      // we set this field to null so that the associated select validation works
      this.facilityHeaderEdit.rpaOperationalStatusRef = null;
      // default active to true - make user explicitly set the new facility to Inactive if desired
      this.facilityHeaderEdit.isFacilityActive = true;
    }
  }

  public getFacilityHeaderEdit() {
    return this.facilityHeaderEdit;
  }

  public getSelectedSiteEdit() {
    return this.selectedSiteEdit;
  }

  public getSelectedSiteDodaac() {
    return this.selectedSiteDodaac;
  }

  private loadSites(): void {
    this.loadingSites = true;
    this.installationSiteService.getAllSites()
      .pipe(takeUntil(this.destroy$))
      .subscribe(sites => {
        this.sites = sites;

        for (const site of sites) {
          // DSE-4641 siteList should only include active sites
          if (site.isRecordActive) {
            this.siteList.push({
              optionValue: site.code + ' - ' + site.name,
              rpsuid: site.rpsuid,
              site: site
            });
          }
        }
        this.loadingSites = false;
      });
  }

  private loadRpaInterestTypeRefs(): void {
    this.loadingRpaInterestTypeRefs = true;
    this.realPropertyLookupService.getRpaInterestTypeRefs()
      .pipe(takeUntil(this.destroy$))
      .subscribe(refs => {
        this.rpaInterestTypeRefs = this.utilService.sortByName(refs, 'code')
          .map(ref => this.mapRpaInterestTypeDisplayText(ref));
        this.loadingRpaInterestTypeRefs = false;
      });
  }

  private loadOperationalStatusRefs(): void {
    this.loadingOperationalStatusRefs = true;
    this.realPropertyLookupService.getRpaOperationalStatusRefs()
      .pipe(takeUntil(this.destroy$))
      .subscribe(refs => {
        this.operationalStatusRefs = this.utilService.sortByName(refs, 'code')
          .map(ref => this.mapOperationalStatusDisplayText(ref));
        this.loadingOperationalStatusRefs = false;
      });
  }

  public goBack() {
    this.navigationService.back();
  }

  public goToFacilityHeaderEdit(): void {
    this.facilityHeaderEdit = new FacilityHeader(this.facilityService.selectedFacility);
    if (!this.utilService.isNullOrEmpty(this.facilityHeaderEdit.rpaOperationalStatusRef.id)) {
      this.facilityHeaderEdit.rpaOperationalStatusRef = this.mapOperationalStatusDisplayText(this.facilityHeaderEdit.rpaOperationalStatusRef);
    }
    if (!this.utilService.isNullOrEmpty(this.facilityHeaderEdit.rpaInterestTypeRef.id)) {
      this.facilityHeaderEdit.rpaInterestTypeRef = this.mapRpaInterestTypeDisplayText(this.facilityHeaderEdit.rpaInterestTypeRef);
    }
    this.selectedSiteString = this.selectedSite.code + ' - ' + this.selectedSite.name;
    this.selectedSiteEdit = this.selectedSite;
    this.selectedInstallEdit = this.selectedInstall;
    this.isFacilityHeaderEditable = true;
  }

  public cancelFacilityHeaderEdit(): void {
    this.facilityHeaderEdit.managedByNodeRef.name = this.facilityService.selectedFacility.managedByNodeRef.name;
    this.facilityHeaderEdit.managedByNodeRef.organizationIdentifier = this.facilityService.selectedFacility.managedByNodeRef.organizationIdentifier;
    this.facilityHeaderEdit.managedByNodeRef.id = this.facilityService.selectedFacility.managedByNodeRef.id;
    this.facilityHeaderEdit.managedByNodeRef.ancestry = this.facilityService.selectedFacility.managedByNodeRef.ancestry;
    this.isFacilityHeaderEditable = false;
  }

  public save(): void {
    if (this.isValid()) {
      this.facilityHeaderEdit.siteRef.rpsuid = this.selectedSiteEdit.rpsuid;
      this.facilityService.updateFacilityHeader(this.facilityHeaderEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe(facilityHeader => {
          this.setFacilityHeader(facilityHeader);
          this.selectedInstall = this.selectedInstallEdit;
          this.notificationService.successMsg('Facility Header has been updated');
          this.isFacilityHeaderEditable = false;

          // refresh Facility Summaries list
          this.facilityService.refreshFacilityManagementDataRequired$.next(true);
        });
    }
  }

  public switchTab(paneName: string) {
    setTimeout(() => {
      this.renderer.selectRootElement('#' + paneName, true).focus();
      this.windowService.scrollToTop();
    }, 100);
  }

  private setFacilityHeader(facilityHeader: FacilityHeader): void {
    this.facilityService.selectedFacility.siteRef = facilityHeader.siteRef;
    this.facilityService.selectedFacility.name = facilityHeader.name;
    this.facilityService.selectedFacility.facilityNumber = facilityHeader.facilityNumber;
    this.facilityService.selectedFacility.facilityRpuid = facilityHeader.facilityRpuid;
    this.facilityService.selectedFacility.yearBuilt = facilityHeader.yearBuilt;
    this.facilityService.selectedFacility.rpaOperationalStatusRef = facilityHeader.rpaOperationalStatusRef;
    this.facilityService.selectedFacility.isPrimaryFacility = facilityHeader.isPrimaryFacility;
    this.facilityService.selectedFacility.managedByNodeRef.id = facilityHeader.managedByNodeRef.id;
    this.facilityService.selectedFacility.managedByNodeRef.name = facilityHeader.managedByNodeRef.name;
    this.facilityService.selectedFacility.managedByNodeRef.ancestry = facilityHeader.managedByNodeRef.ancestry;
    this.facilityService.selectedFacility.managedByNodeRef.organizationIdentifier = facilityHeader.managedByNodeRef.organizationIdentifier;
    this.selectedSite = this.selectedSiteEdit;
    this.selectedInstall = this.selectedInstallEdit;

    this.facilityService.selectedFacility.rpaInterestTypeRef = facilityHeader.rpaInterestTypeRef;
    this.facilityService.setLeaseTab();
  }

  public siteChanged(siteOption: any): void {
    if (!siteOption) {
      this.selectedSiteEdit = null;
      this.selectedInstallEdit = null;
    } else if (typeof siteOption === 'string') {
      this.selectedSiteEdit = null;
      for (let site of this.siteList) {
        if (site.optionValue === siteOption) {
          this.selectedSiteEdit = site.site;
          if (this.selectedSiteEdit.siteDodaac.length > 0) {
            this.selectedSiteDodaac = this.selectedSiteEdit.siteDodaac[0];
          } else {
            this.selectedSiteDodaac = '';
          }
          this.loadInstallationForSite('selectedInstallEdit', this.selectedSiteEdit);
          break;
        }
      }
    } else {
      if (siteOption.site && !this.selectedSiteEdit) {
        this.loadInstallationForSite('selectedInstallEdit', siteOption.site);
      }

      this.selectedSiteEdit = siteOption.site;
      if (this.selectedSiteEdit.siteDodaac.length > 0) {
        this.selectedSiteDodaac = this.selectedSiteEdit.siteDodaac[0];
      } else {
        this.selectedSiteDodaac = '';
      }
    }
  }

  public interestTypeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityHeaderEdit.rpaInterestTypeRef)) {
      this.facilityHeaderEdit.rpaInterestTypeRef = new RpaInterestTypeRef();
    }
  }

  public operationalStatusChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityHeaderEdit.rpaOperationalStatusRef)) {
      this.facilityHeaderEdit.rpaOperationalStatusRef = new RpaOperationalStatusRef();
    }
  }

  public onChangeFacilityStatus(): void {
    if (this.canEditStatusFlag) {
      this.facilityChildrenStatuses = [];
      this.totalChildrenByStatus = 0;
      this.loadingChildCounts = true;
      this.facilityService.getFacilityChildrenStatusCounts(this.facilityHeaderEdit.facilityId, this.facilityService.selectedFacility.isFacilityActive)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.loadingChildCounts = false)
        )
        .subscribe(result => {
          result.forEach(childrenStatus => {
            const currentChildrenStatus: FacilityChildrenStatus = new FacilityChildrenStatus(childrenStatus);
            this.facilityChildrenStatuses.push(currentChildrenStatus);
            this.totalChildrenByStatus = this.totalChildrenByStatus + currentChildrenStatus.count;
          });
          if (this.totalChildrenByStatus === 0) {
            this.confirmActiveChangeYesNoBox.showDialog();
          } else if (this.totalChildrenByStatus > 0 && this.facilityService.selectedFacility.isFacilityActive) {
            this.confirmActiveChangeCloseBox.showDialog();
          } else if (this.totalChildrenByStatus > 0 && !this.facilityService.selectedFacility.isFacilityActive) {
            this.confirmActiveChangeCascadeBox.showDialog();
          }
        });
    }
  }

  public onConfirmStatusChange(action: ButtonTypeEnum, messageBox: LcMessageBox2Component) {
    if (this.canEditStatusFlag) {
      switch (action) {
        case ButtonTypeEnum.Yes:
        case ButtonTypeEnum.YesCascade:
          this.savingStatus = true;
          if (this.facilityService.selectedFacility.isFacilityActive) {
            this.facilityService.setFacilityInactive(this.facilityService.selectedFacility.id)
              .pipe(
                takeUntil(this.destroy$),
                finalize(() => {
                  messageBox.hideDialog();
                  this.savingStatus = false;
                })
              )
              .subscribe(facility => {
                this.facilityHeaderEdit.isFacilityActive = facility.isFacilityActive;
                this.facilityService.selectedFacility.isFacilityActive = facility.isFacilityActive;
                this.facilityService.refreshFacilityManagementDataRequired$.next(true);
                this.spaceService.refreshSpaceManagementDataRequired$.next(true);
                this.notificationService.successMsg('Facility ' + this.facilityService.selectedFacility.name + ' has been set to Inactive');
              }, () => {
                this.facilityHeaderEdit.isFacilityActive = this.facilityService.selectedFacility.isFacilityActive;
              });

          } else {

            this.facilityService.setFacilityActive(this.facilityService.selectedFacility.id, (action === ButtonTypeEnum.YesCascade))
              .pipe(
                takeUntil(this.destroy$),
                finalize(() => {
                  messageBox.hideDialog();
                  this.savingStatus = false;
                })
              )
              .subscribe(facility => {
                this.facilityHeaderEdit.isFacilityActive = facility.isFacilityActive;
                this.facilityService.selectedFacility.isFacilityActive = facility.isFacilityActive;
                this.facilityService.refreshFacilityManagementDataRequired$.next(true);
                this.spaceService.refreshSpaceManagementDataRequired$.next(true);
                this.notificationService.successMsg('Facility ' + this.facilityService.selectedFacility.name + ' has been set to Active');
              }, () => {
                this.facilityHeaderEdit.isFacilityActive = this.facilityService.selectedFacility.isFacilityActive;
              });

          }
          break;
        case ButtonTypeEnum.No:
        case ButtonTypeEnum.Close:
          this.facilityHeaderEdit.isFacilityActive = this.facilityService.selectedFacility.isFacilityActive;
          messageBox.hideDialog();
          setTimeout(() => {
            this.renderer.selectRootElement('#facilityActive').focus();
          }, 100);

          break;
      }
    } else {
      this.facilityHeaderEdit.isFacilityActive = this.facilityService.selectedFacility.isFacilityActive;
    }
  }

  public isOperationalStatusRequired(): boolean {
    return !this.utilService.isNullOrEmpty(this.facilityHeaderEdit.facilityRpuid);
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (this.facilityHeaderEdit.managedByNodeRef === null ||
      !this.facilityHeaderEdit.managedByNodeRef.id ||
      !this.facilityHeaderEdit.managedByNodeRef.name ||
      !this.facilityHeaderEdit.managedByNodeRef.ancestry ||
      !this.facilityHeaderEdit.managedByNodeRef.organizationIdentifier) {
      this.notificationService.errorMsg('Please provide the Organization that is responsible for this Facility.');
      valid = false;
    }

    if (this.facilityHeaderEdit.yearBuilt === null) {
      this.notificationService.errorMsg('Please provide a Facility Built Date');
      valid = false;
    }

    if (!this.isDateValid(this.facilityHeaderEdit.yearBuilt)) {
      this.notificationService.errorMsg('Facility Built Date must not be later than the current date.');
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.facilityHeaderEdit.facilityNumber)) {
      this.notificationService.errorMsg('Please provide a Facility Number');
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.facilityHeaderEdit.name)) {
      this.notificationService.errorMsg('Please provide a Facility Name');
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.selectedSiteEdit)) {
      this.notificationService.errorMsg('Please select a Site to associate with the Facility');
      valid = false;
    }

    if (this.isOperationalStatusRequired() && this.utilService.isNullOrEmpty(this.facilityHeaderEdit.rpaOperationalStatusRef.code)) {
      this.notificationService.errorMsg('Operational Status is required when a Real Property Unique Identifier (RPUID) is entered.');
      valid = false;
    }

    return valid;
  }

  private loadInstallationForSite(type: string, site: Site) {
    this.loadingInstallationForSite = true;
    this.installFetch = type;
    this.installationSiteService.getInstallationForSite(site)
      .pipe(takeUntil(this.destroy$))
      .subscribe(installation => {
        const siteInstallation: Installation = installation;
        if (this.installFetch === 'selectedInstall') {
          this.selectedInstall = siteInstallation;
        } else {
          this.selectedInstallEdit = siteInstallation;
        }
        this.loadingInstallationForSite = false;
      }, () => {
        this.loadingInstallationForSite = false;
        this.notificationService.errorMsg('The Installation associated with Site ' + this.facilityService.selectedSiteOnFacilityManagementView.name + ' was not found');
      });
  }

  public checkFacilityRpuid() {
    this.checkingFacilityRpuid = true;
    this.rpuidCheckSuccess = null;
    this.rpuidCheckFailure = null;
    if (this.facilityHeaderEdit.facilityRpuid === this.facilityService.selectedFacility.facilityRpuid) {
      this.rpuidCheckSuccess = 'The Real Property Unique Identifier (RPUID) is assigned to this Facility';
      this.checkingFacilityRpuid = false;
    } else {
      this.facilityService.isFacilityRpuidUnique(this.facilityHeaderEdit.facilityRpuid)
        .pipe(takeUntil(this.destroy$))
        .subscribe(valid => {
          if (valid) {
            this.rpuidCheckSuccess = 'The Real Property Unique Identifier (RPUID) is unique';
          } else {
            this.rpuidCheckFailure = 'The Real Property Unique Identifier (RPUID) is not unique';
          }
          this.checkingFacilityRpuid = false;
        }, () => {
          this.notificationService.errorMsg('Real Property Unique Identifier (RPUID) for Facility ' + this.facilityHeaderEdit.name + ' could not be checked');
          this.checkingFacilityRpuid = false;
        });
    }
  }

  public isDifferencesWithRpim(facilityToCompare) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      if (this.isDifferenceWithRpimFacilityNumber(facilityToCompare.facilityNumber)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimDateBuilt(facilityToCompare.yearBuilt)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimInterestTypeCode(facilityToCompare.rpaInterestTypeRef.code)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimRPUID(facilityToCompare.facilityRpuid)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimDateBuilt(date) {
    let isDifference = false;
    if (this.facilityService.rpimAsset && this.facilityService.rpimAsset.rpaPlacedInServiceDate) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaPlacedInServiceDate)) {
        isDifference = true;
      } else if (date) {
        const rpimDate = this.datePipe.transform(this.facilityService.rpimAsset.rpaPlacedInServiceDate, ContentConstants.FORMAT_DATE);
        const currDate = this.datePipe.transform(date, ContentConstants.FORMAT_DATE);
        if (rpimDate !== currDate) {
          isDifference = true;
        }
      } else if (this.facilityService.rpimAsset.rpaPlacedInServiceDate === '' && date !== undefined && date !== null && date !== '') {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimFacilityNumber(number) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.facilityNumber, number);
    }
    return isDifference;
  }

  public isDifferenceWithRpimRPUID(rpuid) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.realPropertyUniqueIdentifier, rpuid);
    }
    return isDifference;
  }

  public isDifferenceWithRpimInterestTypeCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaInterestTypeCode, code);
    }
    return isDifference;
  }

  public setFacilityYearBuiltDateToRpir(): void {
    if (this.facilityService.rpimAsset.rpaPlacedInServiceDate) {
      const setDate = new Date(this.datePipe.transform(this.facilityService.rpimAsset.rpaPlacedInServiceDate, 'MM-dd-yyyy'));
      if (this.isDateValid(setDate)) {
        this.facilityHeaderEdit.yearBuilt = setDate;
      } else {
        this.facilityHeaderEdit.yearBuilt = null;
      }
    } else if (this.facilityService.rpimAsset.rpaPlacedInServiceDate === undefined || this.facilityService.rpimAsset.rpaPlacedInServiceDate === null ||
      this.facilityService.rpimAsset.rpaPlacedInServiceDate === '') {
      this.facilityHeaderEdit.yearBuilt = null;
    }
  }

  public setInterestTypeByCode(code) {
    if (code !== undefined && code !== null) {
      for (let i: number = 0; i < this.rpaInterestTypeRefs.length; i++) {
        if (this.rpaInterestTypeRefs[i].code === code) {
          this.facilityHeaderEdit.rpaInterestTypeRef = this.rpaInterestTypeRefs[i];
          break;
        }
      }
    }
  }

  public onShowBackButtonChanged(showBackButton: boolean): void {
    this.showBackButtonState = showBackButton;
  }

  public showBackButton(): boolean {
    if (this.facilityService.facilityActiveTab === 'floors') {
      return this.showBackButtonState;
    } else {
      return (!this.newFacility);
    }
  }

  public currentFacilityChanged(index: number): void {
    this.facilityService.currentFacilityChanged(index);
    this.facilityService.retrieveFacility(this.facilityService.selectedFacilitySummaries[this.facilityService.currentFacilityPosition], false);
  }

  private isDateValid(dateValue?) {
    const date = this.datePipe.transform(dateValue, 'yyyy/MM/dd');
    return date && date.toString() !== 'Invalid Date' && date <= this.datePipe.transform(this.maxDate, 'yyyy/MM/dd');
  }

  private loadCrossModuleData(): void {
    this.isLoading = true;
    if (this.searchShowFloorTab) {
      this.facilityService.navigatingToSpecificTab = true;
      this.facilityService.setFacilityActiveTab('floors');
    }

    this.facilityApiService.getFacilityById(this.searchFacilityId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(facility => {
        this.facilityService.setSelectedFacility(facility);

        this.installationSiteApiService.getSiteByUid(this.facilityService.selectedFacility.siteRef.rpsuid)
          .pipe(takeUntil(this.destroy$))
          .subscribe(site => {
            if (site) {
              this.facilityService.selectedSiteOnFacilityManagementView = site;
              this.facilityService.determineRetrievedCategoryCode(this.facilityService.selectedFacility.categoryCodeId);
              this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityService.selectedFacility.rpaDesignCategoryId);
              this.facilityService.selectActiveFacility(new Facility(this.facilityService.selectedFacility));

              this.loadData();
              this.isLoading = false;
            }
          });
      });
  }

  private mapRpaInterestTypeDisplayText(ref: RpaInterestTypeRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.title}`
    };
  }

  private mapOperationalStatusDisplayText(ref: RpaOperationalStatusRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.definition}`
    };
  }
}
