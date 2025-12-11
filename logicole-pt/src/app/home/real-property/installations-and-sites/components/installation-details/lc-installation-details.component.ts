import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {Installation} from '../../../models/installation.model';
import {OperationalStatus} from '../../../models/operational-status.model';
import {ReportingComponent} from '../../../models/reporting-component.model';
import {NotificationService} from '@lc-services/*';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {DatePipe} from '@angular/common';
import {OperationalStatusRef} from '../../../models/operational-status-ref.model';
import {ReportingComponentRef} from '../../../models/reporting-component-ref.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ContentConstants, ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {RpimInstallation} from '../../../models/rpim-installation.model';
import {MessageBoxConfiguration, Organization, OrganizationRef} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {Site} from '../../../models/site.model';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {PermissionService} from '../../../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-installation-details',
  templateUrl: './lc-installation-details.component.html',
  styles: []
})
export class LcInstallationDetailsComponent implements OnInit, OnDestroy {

  @Input() public newInstallation: boolean = false;
  @Input() public backRouteInfo: RouteInfo;
  public editInstallation: boolean;
  public installationEdit: Installation;
  public operationalStatuses: OperationalStatus[];
  public reportingComponents: ReportingComponent[];
  public selectedStatus: string;
  public CLOSED_CODE: string = 'CLSD';
  public selectedComponent: string;
  public loadingStatusCodes: boolean = false;
  public loadingReportingComponents: boolean = false;
  public rpimInstallation: RpimInstallation;
  public statusElement: string = ElementConstants.REAL_PROPERTY_INSTALLATION_STATUS_EDIT;
  public updateElement: string = ElementConstants.REAL_PROPERTY_INSTALLATION_UPDATE;
  public viewElement: string = ElementConstants.REAL_PROPERTY_INSTALLATION_VIEW;
  public canEditActiveFlag: boolean = false;
  private RPIR_ERROR: string = '#ERR#';
  public loadingOrgs: boolean = false;
  public orgsList: Array<OrganizationRef> = [];

  @ViewChild('confirmInstallationIsActiveBox', { static: true }) public confirmInstallationIsActiveBox: LcMessageBoxComponent;
  public confirmInstallationIsActiveBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('sitesAtInstallationWrapper')
  public sitesAtInstallationWrapperComponent: LcDataWrapperComponent;
  public sitesAtInstallationWrapperSettings: LcDataWrapperSettings = {
    id: 'sitesAtInstallationWrapper',
    title: 'Sites',
    titleIcon: 'fas fa-map-marked-alt',
    dataFields: [
      {name: 'name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'code', label: 'Site Identifier (Service)', sortable: true, filterable: true, exportable: true},
      {name: 'rpsuid', label: 'Site Unique Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'createdDate', label: 'Site Creation Date', sortable: true, filterable: false, exportable: false},
      {name: 'createdDateFormatted', label: 'Site Creation Date', sortable: false, filterable: true, exportable: true},
      {name: 'operationalStatusFormatted', label: 'Operational Status', sortable: true, filterable: true, exportable: true},
      {name: 'reportingComponentRef.description', label: 'Reporting Component', sortable: true, filterable: true, exportable: true},
      {name: 'commandClaimantRef.description', label: 'Command', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeNames', label: 'Responsible Organizations', sortable: false, filterable: false, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter Sites',
      ariaLabel: 'Filter Sites'
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'sites',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };
  public sitesForInstallation: Array<Site> = [];
  public checkingInstallationCode: boolean = false;
  public codeCheckSuccess: string = null;
  public codeCheckFailure: string = null;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private datePipe: DatePipe,
              private dmlesTitleCase: DmlesTitleCasePipe,
              public installationSiteService: InstallationSiteService,
              public realPropertyLookupApiService: RealPropertyLookupApiService,
              public installationSiteApiService: InstallationSiteApiService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private authoritativeDataService: AuthoritativeDataService,
              public permissionService: PermissionService,
              private organizationService: OrganizationService) {
  }

  public ngOnInit() {
    if (this.newInstallation) {
      this.installationEdit = new Installation();
      this.installationEdit.isRecordActive = true;
      this.installationEdit.isVirtualInstallation = false;
      this.installationEdit.createdDate = null;
      this.loadOperationalStatuses();
      this.loadReportingComponents();
      this.canEditActiveFlag = true;
      this.organizationService.orgToFind = '';
      this.organizationService.orgsFound = new Array<Organization>();
    } else {
      this.installationEdit = new Installation(this.installationSiteService.currentInstallation);
      this.loadSites();
      if (this.installationSiteService.currentInstallation) {
        this.authoritativeDataService.getRpimInstallation(this.installationSiteService.currentInstallation.code).subscribe((result) => {
          this.rpimInstallation = result;
        });
      }
      this.canEditActiveFlag = this.permissionService.checkElements(this.statusElement);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isDifferencesWithRpim(installtionToCompare: Installation) {
    let isDifference = false;
    if (this.rpimInstallation) {
      if (this.isDifferenceWithRpimName(installtionToCompare.name)) {
        isDifference = true;
      }

      if (this.isDifferenceWithRpimCode(installtionToCompare.code)) {
        isDifference = true;
      }

      if (this.isDifferenceWithRpimDate(installtionToCompare.createdDate)) {
        isDifference = true;
      }

      if (this.isDifferenceWithRpimOperationalStatus(installtionToCompare.operationalStatusRef.code)) {
        isDifference = true;
      }

      if (this.isDifferenceWithRpimReporting(installtionToCompare.reportingComponentRef.code)) {
        isDifference = true;
      }

      if (this.isDifferenceWithRpimVirtualIndicator(installtionToCompare.isVirtualInstallation)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCode(code) {
    let isDifference = false;
    if (this.rpimInstallation && code) {
      if (this.rpimInstallation.installationCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimName(name) {
    let isDifference = false;
    if (this.rpimInstallation && name) {
      if (this.rpimInstallation.installationName.toLowerCase() !== name.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimOperationalStatus(code) {
    let isDifference = false;
    if (this.rpimInstallation && code) {
      if (this.rpimInstallation.installationOperationalStatusCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimReporting(code) {
    let isDifference = false;
    if (this.rpimInstallation && code) {
      if (this.rpimInstallation.installationReportingComponentCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimVirtualIndicator(code) {
    let isDifference = false;
    if (this.rpimInstallation && code) {
      if (this.rpimInstallation.installationVirtualIndicatorFormatted !== code) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimDate(date) {
    let isDifference = false;
    if (this.rpimInstallation && date) {
      const rpimDate = this.datePipe.transform(this.rpimInstallation.installationCreationDate, ContentConstants.FORMAT_DATE);
      const currDate = this.datePipe.transform(date, ContentConstants.FORMAT_DATE);
      if (rpimDate !== currDate) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  private loadOperationalStatuses() {
    this.loadingStatusCodes = true;
    this.realPropertyLookupApiService.getInstallationOperationalStatusCodes().subscribe(status => {
      this.operationalStatuses = status;
    }).add(() => {
      this.loadingStatusCodes = false;
    });
  }

  public operationalStatusChanged() {
    // Set closed date to null if operational status is changed to any value other than Closed
    if (this.selectedStatus !== this.CLOSED_CODE) {
      this.installationEdit.closedDate = null;
    }
  }

  private loadReportingComponents() {
    this.loadingReportingComponents = true;
    this.realPropertyLookupApiService.getReportingComponents().subscribe(components => {
      this.reportingComponents = components;
    }).add(() => {
      this.loadingReportingComponents = false;
    });
  }

  public reportingComponentChanged() {
  }

  public editInstallationInformation() {
    this.loadOperationalStatuses();
    this.loadReportingComponents();
    this.installationEdit = new Installation(this.installationSiteService.currentInstallation);
    if (this.installationEdit.createdDate) {
      this.installationEdit.createdDate = new Date(this.installationEdit.createdDate.toString());
    }
    this.selectedComponent = this.installationSiteService.currentInstallation.reportingComponentRef.code;
    this.selectedStatus = this.installationSiteService.currentInstallation.operationalStatusRef.code;
    this.editInstallation = true;
    this.installationSiteService.editingAnyInstallationComponent = true;
  }

  public cancelEditInstallationInfo() {
    this.editInstallation = false;
    this.installationSiteService.editingAnyInstallationComponent = false;
  }

  public saveInstallation() {
    if (this.isValid()) {
      if (this.installationEdit.operationalStatusRef.code !== this.selectedStatus) {
        this.installationEdit.operationalStatusRef = this.getOperationalStatusRef(this.selectedStatus);
      }
      if (this.installationEdit.reportingComponentRef.code !== this.selectedComponent) {
        this.installationEdit.reportingComponentRef = this.getReportingComponentRef(this.selectedComponent);
      }
      this.installationSiteApiService.updateInstallation(this.installationEdit).subscribe(updatedInstallation => {
        this.installationSiteService.currentInstallation = updatedInstallation;
        this.notificationService.successMsg('Installation ' + this.installationSiteService.currentInstallation.name + ' has been saved');
        this.editInstallation = false;
        this.installationSiteService.editingAnyInstallationComponent = false;
        this.installationSiteService.loadInstallations();
      });
    }
  }

  public createInstallation() {
    if (this.isValid()) {
      this.installationEdit.operationalStatusRef = this.getOperationalStatusRef(this.selectedStatus);
      this.installationEdit.reportingComponentRef = this.getReportingComponentRef(this.selectedComponent);
      this.installationSiteApiService.createInstallation(this.installationEdit).subscribe(createdInstallation => {
        this.installationSiteService.currentInstallation = createdInstallation;
        this.notificationService.successMsg('Installation ' + this.installationEdit.name + ' has been created');
        this.installationSiteService.loadInstallations();
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATIONS);
      });
    }
  }

  public cancelCreateInstallation() {
    this.navigationService.navigateTo(this.backRouteInfo);
  }

  private isValid() {
    let valid: boolean = false;
    if (!this.installationEdit.name) {
      this.notificationService.errorMsg('Installation Name is required');
    } else if (!this.installationEdit.code) {
      this.notificationService.errorMsg('Installation Identifier is required');
    } else if (!this.installationSiteService.isDateValid(this.installationEdit.createdDate)) {
      this.notificationService.errorMsg('Installation Creation Date is required and cannot be later than today');
    } else if (!this.selectedStatus) {
      this.notificationService.errorMsg('Operational Status is required');
    } else if (!this.selectedComponent) {
      this.notificationService.errorMsg('Reporting Component is required');
    } else if (!this.installationSiteService.isDateValid(this.installationEdit.createdDate)) {
      this.notificationService.errorMsg('Created Date must not be greater than the current date.');
    } else if (this.selectedStatus === this.CLOSED_CODE && !this.installationSiteService.isCloseDateValid(this.installationEdit.createdDate, this.installationEdit.closedDate)) {
      this.notificationService.errorMsg('When Operational Status is Closed, Installation Closed Date is required and must be greater than Created Date');
    } else if (this.selectedStatus !== this.CLOSED_CODE && this.installationSiteService.isDateValid(this.installationEdit.closedDate)) {
      this.notificationService.errorMsg('Operational Status is not set to Closed.  The Close Date should be removed');
    } else if (this.newInstallation && this.installationEdit.managedByNodeRef === null || this.installationEdit.managedByNodeRef.length < 1) {
      this.notificationService.errorMsg('Responsible Organization is required');
    } else {
      valid = true;
    }
    return valid;
  }

  public setRpirInstallatinName() {
    this.installationEdit.name = this.dmlesTitleCase.transform(this.rpimInstallation.installationName);
  }

  public setInstallationCreatedDate(newValue?): void {
    if (this.installationSiteService.isDateValid(newValue)) {
      this.installationEdit.createdDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.installationEdit.createdDate = null;
    }
  }

  public setInstallationCreatedDateToRpir(): void {
    const setDate = new Date(this.datePipe.transform(this.rpimInstallation.installationCreationDate, 'MM/dd/yyyy'));
    if (this.installationSiteService.isDateValid(setDate)) {
      this.installationEdit.createdDate = setDate;
    } else {
      this.installationEdit.createdDate = null;
    }
  }

  public setInstallationCloseDate(newValue?): void {
    if (this.installationSiteService.isDateValid(newValue)) {
      this.installationEdit.closedDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.installationEdit.closedDate = null;
    }
  }

  public setInstallationCloseDateToRpir(): void {
    const setCloseDate = new Date(this.datePipe.transform(this.rpimInstallation.installationCloseDate, 'MM/dd/yyyy'));
    if (this.installationSiteService.isDateValid(setCloseDate)) {
      this.installationEdit.closedDate = setCloseDate;
    } else {
      this.installationEdit.closedDate = null;
    }
  }

  private getOperationalStatusRef(code: string) {
    const statusRef: OperationalStatusRef = new OperationalStatusRef();
    this.operationalStatuses.forEach((status: OperationalStatus) => {
      if (status.code === code) {
        statusRef.id = status.id;
        statusRef.code = status.code;
        statusRef.definition = status.definition;
      }
    });
    return statusRef;
  }

  private getReportingComponentRef(code: string) {
    const reportingRef: ReportingComponentRef = new ReportingComponentRef();
    this.reportingComponents.forEach((component: ReportingComponent) => {
      if (component.code === code) {
        reportingRef.id = component.id;
        reportingRef.code = component.code;
        reportingRef.description = component.description;
      }
    });
    return reportingRef;
  }

  public showConfirmInstallationIsActiveBox() {
    if (!this.newInstallation && this.canEditActiveFlag) {
      this.confirmInstallationIsActiveBox.showDialog();
    }
  }

  public confirmInstallationInactive(action: string) {
    if (this.canEditActiveFlag && action === 'Yes') {
      if (this.installationSiteService.currentInstallation.isRecordActive) {
        this.installationSiteApiService.setInstallationInActive(this.installationSiteService.currentInstallation.id).subscribe(installation => {
          this.installationEdit.isRecordActive = installation.isRecordActive;
          this.installationSiteService.currentInstallation.isRecordActive = installation.isRecordActive;
          this.notificationService.successMsg('Installation ' + this.installationSiteService.currentInstallation.name + ' has been set to Inactive');
          this.installationSiteService.loadInstallations();
        }, _ => {
          this.installationEdit.isRecordActive = this.installationSiteService.currentInstallation.isRecordActive;
        });
      } else {
        this.installationSiteApiService.setInstallationActive(this.installationSiteService.currentInstallation.id).subscribe(installation => {
          this.installationEdit.isRecordActive = installation.isRecordActive;
          this.installationSiteService.currentInstallation.isRecordActive = installation.isRecordActive;
          this.notificationService.successMsg('Installation ' + this.installationSiteService.currentInstallation.name + ' has been set to Active');
          this.installationSiteService.loadInstallations();
        }, _ => {
          this.installationEdit.isRecordActive = this.installationSiteService.currentInstallation.isRecordActive;
        });
      }
    } else {
      this.installationEdit.isRecordActive = this.installationSiteService.currentInstallation.isRecordActive;
    }
  }

  public loadSites() {
    this.installationSiteService.loadingSites = true;
    if (this.installationSiteService.currentInstallation) {
      this.sitesAtInstallationWrapperSettings.title = 'Sites at ' + this.installationSiteService.currentInstallation.name;

      this.installationSiteApiService.getSitesForInstallation(this.installationSiteService.currentInstallation.id).subscribe(sites => {
        this.sitesForInstallation = sites;
        this.installationSiteService.countSitesForInstallation = this.sitesForInstallation.length;
        if (this.sitesAtInstallationWrapperComponent) {
          this.sitesAtInstallationWrapperComponent.populateDataList(this.sitesForInstallation);
        }
        this.installationSiteService.sitesLoadedSuccessfully = true;
      }, _ => {
        this.installationSiteService.countSitesForInstallation = 0;
        this.installationSiteService.sitesLoadedSuccessfully = false;
      }).add(() => {
        this.installationSiteService.loadingSites = false;
      });
    }
  }

  public sitesAtInstallationDataDisplayUpdated(data: any): void {
    this.sitesForInstallation = data.length ? data : [];
  }

  public trackActiveSite(index: number, site: Site) {
    return site.id;
  }

  public activeSiteSelected(site: Site): void {
    this.installationSiteService.currentSite = site;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
  }

  public checkInstallationCode() {
    this.checkingInstallationCode = true;
    this.codeCheckSuccess = null;
    this.codeCheckFailure = null;
    if (this.installationEdit.code === this.installationSiteService.currentInstallation.code) {
      this.codeCheckSuccess = 'The Identifier is assigned to this Installation';
      this.checkingInstallationCode = false;
    } else {
      this.installationSiteApiService.isInstallationCodeUnique(this.installationEdit.code).subscribe(valid => {
        if (valid) {
          this.codeCheckSuccess = 'The Identifier is unique';
        } else {
          this.codeCheckFailure = 'The Identifier is not unique';
        }
      }).add(() => {
        this.checkingInstallationCode = false;
      });
    }
  }

  public doesRpirDataContainError(data: any) {
    let containsError = false;
    if (data && data.toUpperCase() === this.RPIR_ERROR) {
      containsError = true;
    }
    return containsError;
  }

  public isRecordActive() {
    return (this.installationSiteService.currentInstallation?.isRecordActive || false);
  }

  public onOrgFound($event) {
    const orgFoundId = $event;
    if (orgFoundId) {
      this.loadingOrgs = true;
      this.organizationService.getOrganization(orgFoundId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(org => {
          this.loadingOrgs = false;
          if (!this.installationEdit.managedByNodeRef) {
            this.installationEdit.managedByNodeRef = [];
          }
          const managedBy: OrganizationRef = new OrganizationRef();
          managedBy.name = org.name;
          managedBy.organizationIdentifier = org.organizationIdentifier;
          managedBy.id = org.id;
          managedBy.ancestry = org.ancestry;
          if (!this.orgAlreadyInList(managedBy)) {
            this.orgsList.push(managedBy);
          }
        });
    }
  }

  private orgAlreadyInList(managedBy: OrganizationRef): boolean {
    let alreadyIn: boolean = false;
    for (const val of this.orgsList) {
      if (val.id === managedBy.id && val.name === managedBy.name) {
        alreadyIn = true;
        break;
      }
    }
    return alreadyIn;
  }
}
