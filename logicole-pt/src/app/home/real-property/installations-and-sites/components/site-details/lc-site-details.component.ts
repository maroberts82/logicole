import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {Site} from '../../../models/site.model';
import {OperationalStatus} from '../../../models/operational-status.model';
import {ReportingComponent} from '../../../models/reporting-component.model';
import {LoggerService} from '@lc-logger-service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {NotificationService} from '@lc-services/*';
import {CommandClaimant} from '../../../models/command-claimant.model';
import {DatePipe} from '@angular/common';
import {EpaRegion} from '../../../models/epa-region.model';
import {GsaRegion} from '../../../models/gsa-region.model';
import {MetroStatisticalArea} from '../../../models/metro-statistical-area.model';
import {OperationalStatusRef} from '../../../models/operational-status-ref.model';
import {ReportingComponentRef} from '../../../models/reporting-component-ref.model';
import {CommandClaimantRef} from '../../../models/command-claimant-ref.model';
import {EpaRegionRef} from '../../../models/epa-region-ref.model';
import {GsaRegionRef} from '../../../models/gsa-region-ref.model';
import {MetroStatisticalAreaRef} from '../../../models/metro-statistical-area-ref.model';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Installation} from '../../../models/installation.model';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {InstallationSiteOrganizationParent} from '../../../models/installation-site-organization-parent.model';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {RpimSite} from '../../../models/rpim-site.model';
import {MeasurementUnit} from '../../../models/measurement-unit.model';
import {AddressStreetPostDirectionCode} from '../../../models/address-street-post-direction-code.model';
import {AddressStreetTypeCode} from '../../../models/address-street-type-code.model';
import {AddressTypeCode} from '../../../models/address-type-code.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {Facility} from '../../../models/facility.model';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityService} from '../../../services/facility.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {PermissionService} from '../../../../../services/permission.service';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {UtilService} from '../../../../../services/util.service';
import {FacilitySummary} from '../../../models/facility-summary.model';

@Component({
  selector: 'lc-site-details',
  templateUrl: './lc-site-details.component.html',
  styles: []
})
export class LcSiteDetailsComponent implements OnInit {

  @Input() public newSite: boolean = false;
  public editSite: boolean;
  public siteEdit: Site;
  public operationalStatuses: OperationalStatus[];
  public reportingComponents: ReportingComponent[];
  public commandClaimants: CommandClaimant[];
  public epaRegions: EpaRegion[];
  public gsaRegions: GsaRegion[];
  public metroStatisticalAreas: MetroStatisticalArea[];
  public siteInstallations: InstallationSiteOrganizationParent[];
  public measurementUnits: MeasurementUnit[];
  public addressStreetPostDirectionCodes: AddressStreetPostDirectionCode[];
  public addressStreetTypeCodes: AddressStreetTypeCode[];
  public addressTypeCodes: AddressTypeCode[];
  public rpimSite: RpimSite;
  public selectedStatus: string;
  public selectedComponent: string;
  public selectedClaimant: string;
  public selectedEpaRegion: string;
  public selectedGsaRegion: string;
  public selectedMetroStatisticalArea: string;
  public selectedRuralUrbanCode: string;
  public selectedInstall: string;
  public siteInstallation: Installation;
  public selectedMetroArea: MetroStatisticalArea = new MetroStatisticalArea();
  public selectedInstallation: InstallationSiteOrganizationParent = new InstallationSiteOrganizationParent();
  private saveSelectedInstall: string;
  public saveSelectedInstallation: InstallationSiteOrganizationParent = new InstallationSiteOrganizationParent();
  public selectedCommandClaimant: CommandClaimant = new CommandClaimant();
  public loadingStatusCodes: boolean = false;
  public loadingReportingComponents: boolean = false;
  public loadingCommandClaimants: boolean = false;
  public loadingEpaRegions: boolean = false;
  public loadingGsaRegions: boolean = false;
  public loadingMetroStatisticalAreas: boolean = false;
  public loadingInstallations: boolean = false;
  public loadingMeasurementUnits: boolean = false;
  public loadingAddressStreetPostDirectionCodes: boolean = false;
  public loadingAddressStreetTypeCodes: boolean = false;
  public loadingAddressTypeCodes: boolean = false;
  public siteMetroAreaList: Array<any> = [];
  public siteRuralUrbanCodeList: Array<any> = [];
  public siteInstallationList: Array<any> = [];
  public siteCommandClaimantList: Array<any> = [];
  public panelDetailsCollapsed: boolean = false;
  public panelRegionsCollapsed: boolean = true;
  public panelAddressCollapsed: boolean = true;
  public panelFacilitiesForSiteCollapsed: boolean = false;
  public editingGeneral: boolean = false;
  public editingRegion: boolean = false;
  public editingAddress: boolean = false;
  public canEditActiveFlag: boolean = false;
  public CLOSED_CODE: string = 'CLSD';
  private RPIR_ERROR: string = '#ERR#';
  private MAX_DECIMAL_DIGITS: number = 5;
  private MAX_DECIMAL_DIGITS_STRING: string = 'five';

  @ViewChild('siteHasActiveFacilitiesBox', { static: true }) public siteHasActiveFacilitiesBox: LcMessageBoxComponent;
  public siteHasActiveFacilitiesBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('confirmSiteIsActiveBox', { static: true }) public confirmSiteIsActiveBox: LcMessageBoxComponent;
  public confirmSiteIsActiveBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public numberActiveFacilities: number = 0;

  @ViewChild('facilitiesAtSiteWrapper')
  public facilitiesAtSiteWrapperComponent: LcDataWrapperComponent;
  public facilitiesAtSiteWrapperSettings: LcDataWrapperSettings = {
    id: 'facilitiesAtSiteWrapper',
    title: 'Facilities',
    titleIcon: 'fas fa-city',
    dataFields: [
      {name: 'name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRpuid', label: 'RPUID', sortable: true, filterable: true, exportable: true},
      {name: 'yearBuilt', label: 'Date Built', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {name: 'facilityType', label: 'Facility Type', sortable: true, filterable: true, exportable: true},
      {name: 'assetType', label: 'Asset Type', sortable: true, filterable: true, exportable: true},
      {name: 'constructionType', label: 'Construction Type', sortable: true, filterable: true, exportable: true},
      {name: 'commandClaimantCode', label: 'Command Code', sortable: true, filterable: true, exportable: true},
      {name: 'serviceAgencyName', label: 'Service/Agency', sortable: true, filterable: true, exportable: true},
      {name: 'unitOfMeasureValueFormatted', label: 'Primary Measurement', sortable: false, filterable: true, exportable: true},
      {name: 'primaryUnitOfMeasureValueFormatForSort', label: 'Primary Measurement', sortable: true, filterable: false, exportable: false},
      {name: 'interestType', label: 'Interest Type', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Responsible Organization', sortable: true, filterable: true, exportable: true},
      {name: 'isFacilityActiveFormatted', label: 'Record Status', sortable: false, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter Facilities',
      ariaLabel: 'Filter Facilities'
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'isFacilityActiveFormatted'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'facilities',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true
  };

  public areFacilitiesLoading: boolean = false;
  public currentFacilities: FacilitySummary[] = [];
  public checkingSiteCode: boolean = false;
  public codeCheckSuccess: string = null;
  public codeCheckFailure: string = null;
  public checkingSiteId: boolean = false;
  public idCheckSuccess: string = null;
  public idCheckFailure: string = null;
  public statusElement: string = ElementConstants.REAL_PROPERTY_SITE_STATUS_EDIT;
  public viewElement: string = ElementConstants.REAL_PROPERTY_SITE_VIEW;
  public createElement: string = ElementConstants.REAL_PROPERTY_SITE_CREATE;
  public updateElement: string = ElementConstants.REAL_PROPERTY_SITE_UPDATE;
  private isLatitudeValid: boolean = true;
  private isLongitudeValid: boolean = true;

  constructor(private logger: LoggerService,
              private datePipe: DatePipe,
              private dmlesTitleCase: DmlesTitleCasePipe,
              public installationSiteService: InstallationSiteService,
              public realPropertyLookupApiService: RealPropertyLookupApiService,
              public installationSiteApiService: InstallationSiteApiService,
              private notificationService: NotificationService, private arraySortPipe: ArraySortPipePipe,
              private navigationService: StateNavigationService,
              private authoritativeDataService: AuthoritativeDataService,
              public facilityService: FacilityService,
              private facilityApiService: FacilityApiService,
              public permissionService: PermissionService,
              public utilService: UtilService) { }

  public ngOnInit() {
    if (this.newSite) {
      this.siteEdit = new Site();
      this.siteEdit.isRecordActive = true;
      this.siteEdit.isLeased = false;
      this.siteEdit.isPrimary = false;
      this.siteEdit.createdDate = null;
      this.siteEdit.releaseDate = null;
      this.siteEdit.closedDate = null;
      this.installationSiteService.currentSite = new Site(this.siteEdit);
      this.loadOperationalStatuses();
      this.loadReportingComponents();
      this.loadCommandClaimants();
      this.loadEpaRegions();
      this.loadGsaRegions();
      this.loadRuralUrbanCodes();
      this.loadInstallations();
      this.panelRegionsCollapsed = true;
      this.panelAddressCollapsed = true;
      this.canEditActiveFlag = true;
      this.isLatitudeValid = true;
      this.isLongitudeValid = true;
    } else {
      this.siteEdit = new Site(this.installationSiteService.currentSite);
      this.loadInstallationForSite();
      this.initializeInstallationForSite();
      this.authoritativeDataService.getRpimSite(this.installationSiteService.currentSite.rpsuid).subscribe((result) => {
        this.rpimSite = result;
      });
      this.loadFacilitiesAtSite();
      this.isLatitudeValid = true;
      this.isLongitudeValid = true;
    }
    this.loadMetroStatisticalAreas();
    this.loadMeasurementUnits();
    this.loadAddressStreetTypeCodes();
    this.loadAddressTypeCodes();
    this.loadAddressStreetPostDirectionCodes();
  }

  private determineCanEditActiveFlag() {
    if (this.siteInstallation) {
      this.canEditActiveFlag = this.permissionService.checkElements(this.updateElement);
      this.canEditActiveFlag = this.permissionService.checkElements(this.statusElement);
    }
  }

  private loadOperationalStatuses() {
    this.loadingStatusCodes = true;
    this.realPropertyLookupApiService.getSiteOperationalStatusCodes().subscribe(status => {
      this.operationalStatuses = status;
      this.operationalStatuses = this.arraySortPipe.transform(this.operationalStatuses, 'code');
    }).add(() => {
      this.loadingStatusCodes = false;
    });
  }

  private loadReportingComponents() {
    this.loadingReportingComponents = true;
    this.realPropertyLookupApiService.getReportingComponents().subscribe(components => {
      this.reportingComponents = components;
      this.reportingComponents = this.arraySortPipe.transform(this.reportingComponents, 'code');
    }).add(() => {
      this.loadingReportingComponents = false;
    });
  }

  private loadCommandClaimants() {
    this.loadingCommandClaimants = true;
    this.realPropertyLookupApiService.getCommandClaimants().subscribe(commandClaimants => {
      this.commandClaimants = commandClaimants;
      this.commandClaimants = this.arraySortPipe.transform(this.commandClaimants, 'description');
      this.assignCommandClaimant();
    }).add(() => {
      this.loadingCommandClaimants = false;
    });
  }

  private assignCommandClaimant() {
    this.siteCommandClaimantList = [];
    for (let commandClaimant of this.commandClaimants) {
      const currentCommandClaimant: any = commandClaimant;
      this.siteCommandClaimantList.push({
        optionValue: currentCommandClaimant.description,
        id: currentCommandClaimant.id,
        code: currentCommandClaimant.code,
        description: currentCommandClaimant.description
      });
      if (this.installationSiteService.currentSite.commandClaimantRef && commandClaimant.id === this.installationSiteService.currentSite.commandClaimantRef.id) {
        this.selectedClaimant = commandClaimant.description;
      }
    }
  }

  public commandClaimantChanged(selectedCommandClaimant: any) {
    if (!selectedCommandClaimant) {
      this.selectedCommandClaimant.id = this.selectedCommandClaimant.code = this.selectedCommandClaimant.description = '';
    } else if (typeof selectedCommandClaimant === 'string') {
      for (let command of this.siteCommandClaimantList) {
        if (command.optionValue === selectedCommandClaimant) {
          this.selectedCommandClaimant.id = command.id;
          this.selectedCommandClaimant.code = command.code;
          this.selectedCommandClaimant.description = command.description;
          break;
        }
      }
    } else {
      this.selectedCommandClaimant.id = selectedCommandClaimant.id;
      this.selectedCommandClaimant.code = selectedCommandClaimant.code;
      this.selectedCommandClaimant.description = selectedCommandClaimant.description;
      this.selectedClaimant = selectedCommandClaimant.description;
    }
  }

  private loadEpaRegions() {
    this.loadingEpaRegions = true;
    this.realPropertyLookupApiService.getEpaRegions().subscribe(epaRegions => {
      this.epaRegions = epaRegions;
    }).add(() => {
      this.loadingEpaRegions = false;
    });
  }

  private loadGsaRegions() {
    this.loadingGsaRegions = true;
    this.realPropertyLookupApiService.getGsaRegions().subscribe(gsaRegions => {
      this.gsaRegions = gsaRegions;
    }).add(() => {
      this.loadingGsaRegions = false;
    });
  }

  private loadRuralUrbanCodes() {
    this.siteRuralUrbanCodeList = [];
    this.siteRuralUrbanCodeList.push({
      code: 'R',
      description: 'Rural'
    });
    this.siteRuralUrbanCodeList.push({
      code: 'U',
      description: 'Urban'
    });
  }

  private loadMetroStatisticalAreas() {
    this.loadingMetroStatisticalAreas = true;
    this.realPropertyLookupApiService.getMetroStatisticalAreas().subscribe(metroStatisticalAreas => {
      this.metroStatisticalAreas = metroStatisticalAreas;
      this.assignMetroArea();
    }).add(() => {
      this.loadingMetroStatisticalAreas = false;
    });
  }

  private assignMetroArea() {
    this.siteMetroAreaList = [];
    this.selectedMetroStatisticalArea = '';
    for (let metroArea of this.metroStatisticalAreas) {
      const currentMetroArea: any = metroArea;
      this.siteMetroAreaList.push({
        optionValue: currentMetroArea.code + ' - ' + currentMetroArea.description + ' - ' + currentMetroArea.principalCityName,
        id: currentMetroArea.id,
        code: currentMetroArea.code,
        description: currentMetroArea.description,
        principalCityName: currentMetroArea.principalCityName
      });
      if (this.installationSiteService.currentSite.metroStatisticalAreaRef && metroArea.id === this.installationSiteService.currentSite.metroStatisticalAreaRef.id) {
        this.selectedMetroStatisticalArea = metroArea.code + ' - ' + metroArea.description + ' - ' + metroArea.principalCityName;
      }
    }
  }

  public metroAreaChanged(selectedMetroArea: any) {
    if (!selectedMetroArea) {
      this.selectedMetroArea.id = this.selectedMetroArea.code = this.selectedMetroArea.description = '';
      this.selectedMetroStatisticalArea = '';
    } else if (typeof selectedMetroArea === 'string') {
      for (let metroArea of this.siteMetroAreaList) {
        if (metroArea.optionValue === selectedMetroArea) {
          this.selectedMetroArea.id = metroArea.id;
          this.selectedMetroArea.code = metroArea.code;
          this.selectedMetroArea.description = metroArea.description;
          break;
        }
      }
    } else {
      this.selectedMetroArea.id = selectedMetroArea.id;
      this.selectedMetroArea.code = selectedMetroArea.code;
      this.selectedMetroArea.description = selectedMetroArea.description;
      this.selectedMetroStatisticalArea = selectedMetroArea.code + ' - ' + selectedMetroArea.description + ' - ' + selectedMetroArea.principalCityName;
    }
  }

  private loadInstallations() {
    this.loadingInstallations = true;
    this.installationSiteApiService.getParentsForSites().subscribe(installations => {
      this.siteInstallations = installations;
      this.siteInstallations = this.arraySortPipe.transform(this.siteInstallations, 'name');
      this.assignInstallation();
      if (this.editSite) {
        this.loadInstallationForSite();
      }
    }).add(() => {
      this.loadingInstallations = false;
    });
  }

  private assignInstallation() {
    this.siteInstallationList = [];
    for (let installation of this.siteInstallations) {
      const currentInstallation: any = installation;
      this.siteInstallationList.push({
        optionValue: currentInstallation.name + ' - ' + currentInstallation.label,
        id: currentInstallation.id,
        name: currentInstallation.name,
        label: currentInstallation.label
      });
      this.selectedInstall = '';
    }
  }

  public installationChanged(selectedInstallation: any) {
    if (!selectedInstallation) {
      this.selectedInstallation.id = this.selectedInstallation.label = this.selectedInstallation.name = '';
    } else if (typeof selectedInstallation === 'string') {
      this.selectedInstallation.id = null;
      this.selectedInstallation.label = null;
      this.selectedInstallation.name = null;
      for (let installation of this.siteInstallationList) {
        if (installation.optionValue === selectedInstallation) {
          this.selectedInstallation.id = installation.id;
          this.selectedInstallation.label = installation.label;
          this.selectedInstallation.name = installation.name;
          break;
        }
      }
    } else {
      this.selectedInstallation.id = selectedInstallation.id;
      this.selectedInstallation.label = selectedInstallation.label;
      this.selectedInstallation.name = selectedInstallation.name;
      this.selectedInstall = selectedInstallation.name + ' - ' + selectedInstallation.label;
    }
  }

  private loadInstallationForSite() {
    this.installationSiteService.loadingInstallationForSite = true;
    this.installationSiteApiService.getInstallationForSite(this.installationSiteService.currentSite).subscribe(installation => {
      this.siteInstallation = installation;
      this.determineCanEditActiveFlag();
      this.selectedInstall = this.siteInstallation.name + ' - ' + this.siteInstallation.code;
      const installationOrg: InstallationSiteOrganizationParent = new InstallationSiteOrganizationParent();
      installationOrg.id = this.siteInstallation.id;
      installationOrg.label = this.siteInstallation.code;
      installationOrg.name = this.siteInstallation.name;
      this.installationChanged(installationOrg);
    }).add(() => {
      this.installationSiteService.loadingInstallationForSite = false;
    });
  }

  private initializeInstallationForSite() {
    this.installationSiteService.loadingInstallationForSite = true;
    this.installationSiteApiService.getInstallationForSite(this.installationSiteService.currentSite).subscribe(installation => {
      this.saveSelectedInstall = installation.name + ' - ' + installation.code;
      this.saveSelectedInstallation = new InstallationSiteOrganizationParent();
      this.saveSelectedInstallation.id = installation.id;
      this.saveSelectedInstallation.label = installation.code;
      this.saveSelectedInstallation.name = installation.name;
    }).add(() => {
      this.installationSiteService.loadingInstallationForSite = false;
    });
  }

  private loadMeasurementUnits() {
    this.loadingMeasurementUnits = true;
    this.realPropertyLookupApiService.getMeasurementUnits().subscribe(units => {
      this.measurementUnits = units;
      this.measurementUnits = this.arraySortPipe.transform(this.measurementUnits, 'name');
      this.loadingMeasurementUnits = false;
    });
  }

  private loadAddressStreetPostDirectionCodes() {
    this.loadingAddressStreetPostDirectionCodes = true;
    this.realPropertyLookupApiService.getAddressStreetPostDirectionCodes().subscribe(codes => {
      this.addressStreetPostDirectionCodes = codes;
      this.addressStreetPostDirectionCodes = this.arraySortPipe.transform(this.addressStreetPostDirectionCodes, 'code');
    }).add(() => {
      this.loadingAddressStreetPostDirectionCodes = false;
    });
  }

  private loadAddressStreetTypeCodes() {
    this.loadingAddressStreetTypeCodes = true;
    this.realPropertyLookupApiService.getAddressStreetTypeCodes().subscribe(codes => {
      this.addressStreetTypeCodes = codes;
      this.addressStreetTypeCodes = this.arraySortPipe.transform(this.addressStreetTypeCodes, 'code');
    }).add(() => {
      this.loadingAddressStreetTypeCodes = false;
    });
  }

  private loadAddressTypeCodes() {
    this.loadingAddressTypeCodes = true;
    this.realPropertyLookupApiService.getAddressTypeCodes().subscribe(codes => {
      this.addressTypeCodes = codes;
      this.addressTypeCodes = this.arraySortPipe.transform(this.addressTypeCodes, 'code');
    }).add(() => {
      this.loadingAddressTypeCodes = false;
    });
  }

  public addressStreetTypeCodeChanged() {
  }

  public isDifferencesWithRpim(siteToCompare: Site) {
    let isDifference = false;
    if (this.rpimSite) {
      if (this.isDifferenceWithRpimName(siteToCompare.name)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimCode(siteToCompare.code)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimRpuid(siteToCompare.rpsuid)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimPrimarySite(siteToCompare.isPrimary)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimLeasedSite(siteToCompare.isLeased)) {
        isDifference = true;
      }
      if (siteToCompare.operationalStatusRef && this.isDifferenceWithRpimOperationalStatus(siteToCompare.operationalStatusRef.code)) {
        isDifference = true;
      }
      if (this.saveSelectedInstallation && this.isDifferenceWithRpimInstallationCode(this.saveSelectedInstallation.label)) {
        isDifference = true;
      }
      if (this.saveSelectedInstallation && this.isDifferenceWithRpimInstallationName(this.saveSelectedInstallation.name)) {
        isDifference = true;
      }
      if (siteToCompare.commandClaimantRef && this.isDifferenceWithRpimCommandClaimant(siteToCompare.commandClaimantRef.code)) {
        isDifference = true;
      }
      if (siteToCompare.reportingComponentRef && this.isDifferenceWithRpimReportingComponent(siteToCompare.reportingComponentRef.code)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimCreatedDate(siteToCompare.createdDate)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimClosedDate(siteToCompare.closedDate)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimReleaseDate(siteToCompare.releaseDate)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimReleaseDate(date) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteReleaseDate)) {
      isDifference = true;
    } else if (this.rpimSite && this.rpimSite.siteReleaseDate && date) {
      const rpimDate = this.datePipe.transform(this.rpimSite.siteReleaseDate, ContentConstants.FORMAT_DATE);
      const currDate = this.datePipe.transform(date, ContentConstants.FORMAT_DATE);
      if (rpimDate !== currDate) {
        isDifference = true;
      }
    } else if (this.rpimSite && this.rpimSite.siteReleaseDate === '' && date !== undefined && date !== null && date !== '') {
      isDifference = true;
    }
    return isDifference;
  }

  public isDifferenceWithRpimClosedDate(date) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteCloseDate)) {
      isDifference = true;
    } else if (this.rpimSite && this.rpimSite.siteCloseDate && date) {
      const rpimDate = this.datePipe.transform(this.rpimSite.siteCloseDate, ContentConstants.FORMAT_DATE);
      const currDate = this.datePipe.transform(date, ContentConstants.FORMAT_DATE);
      if (rpimDate !== currDate) {
        isDifference = true;
      }
    } else if (this.rpimSite && this.rpimSite.siteCloseDate === '' && date !== undefined && date !== null && date !== '') {
      isDifference = true;
    }
    return isDifference;
  }

  public isDifferenceWithRpimCreatedDate(date) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteCreationDate)) {
      isDifference = true;
    } else if (this.rpimSite && this.rpimSite.siteCreationDate && date) {
      const rpimDate = this.datePipe.transform(this.rpimSite.siteCreationDate, ContentConstants.FORMAT_DATE);
      const currDate = this.datePipe.transform(date, ContentConstants.FORMAT_DATE);
      if (rpimDate !== currDate) {
        isDifference = true;
      }
    } else if (this.rpimSite && this.rpimSite.siteCreationDate === '' && date !== undefined && date !== null && date !== '') {
      isDifference = true;
    }
    return isDifference;
  }

  public isDifferenceWithRpimReportingComponent(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteReportingComponentCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.siteReportingComponentCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCommandClaimant(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteCommandClaimantCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.siteCommandClaimantCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimInstallationCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.installationCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.installationCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimInstallationName(name) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.installationName)) {
      isDifference = true;
    } else if (this.rpimSite && name) {
      if (this.rpimSite.installationName.toLowerCase() !== name.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimOperationalStatus(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteOperationalStatusCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.siteOperationalStatusCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimLeasedSite(isLeased) {
    let isDifference = false;
    if (this.rpimSite) {
      if (this.doesRpirDataContainError(this.rpimSite.leasedSiteIndicator)) {
        isDifference = true;
      } else if (isLeased !== null && isLeased !== undefined) {
        if ((this.rpimSite.leasedSiteIndicator === 'Y' && !isLeased) ||
            (this.rpimSite.leasedSiteIndicator === 'N' && isLeased)) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimPrimarySite(isPrimary) {
    let isDifference = false;
    if (this.rpimSite) {
      if (this.doesRpirDataContainError(this.rpimSite.sitePrimaryIndicator)) {
        isDifference = true;
      } else if (isPrimary !== null && isPrimary !== undefined) {
        if ((this.rpimSite.sitePrimaryIndicator === 'Y' && !isPrimary) ||
            (this.rpimSite.sitePrimaryIndicator === 'N' && isPrimary)) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimName(name) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteName)) {
      isDifference = true;
    } else if (this.rpimSite && name) {
      if (this.rpimSite.siteName.toLowerCase() !== name.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimRpuid(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.realPropertySiteUniqueIdentifier)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.realPropertySiteUniqueIdentifier.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.siteCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferencesWithRpimRegion(siteToCompare) {
    let isDifference = false;
    if (this.rpimSite) {
      if (this.doesRpirDataContainError(this.rpimSite.epaRegionCode) ||
          siteToCompare.epaRegionRef && this.isDifferenceWithRpimEPA(siteToCompare.epaRegionRef.code)) {
        isDifference = true;
      }
      if (this.doesRpirDataContainError(this.rpimSite.gsaRegionCode) ||
          siteToCompare.gsaRegionRef && this.isDifferenceWithRpimGSA(siteToCompare.gsaRegionRef.code)) {
        isDifference = true;
      }
      if (this.doesRpirDataContainError(this.rpimSite.metroStatisticalAreaCode) ||
          (siteToCompare.metroStatisticalAreaRef && this.isDifferenceWithRpimMetroStat(siteToCompare.metroStatisticalAreaRef.code))) {
        isDifference = true;
      }
      if (this.doesRpirDataContainError(this.rpimSite.congressionalDistrictCode) ||
          this.isDifferenceWithRpimDistrictCode(siteToCompare.congressionalDistrictCode)) {
        isDifference = true;
      }
      if (this.doesRpirDataContainError(this.rpimSite.siteRuralUrbanCode) ||
          this.isDifferenceWithRpimUrbanCode(siteToCompare.ruralUrbanCode)) {
        isDifference = true;
      }
      if (this.doesRpirDataContainError(this.rpimSite.siteLandTotalAreaQuantity) ||
          siteToCompare.landArea && this.isDifferenceWithRpimLandArea(siteToCompare.landArea.value)) {
        isDifference = true;
      }
      if (this.doesRpirDataContainError(this.rpimSite.siteLandTotalAreaUnitOfMeasureCode) ||
          siteToCompare.landArea && this.isDifferenceWithRpimLandAreaUnitofMeasure(siteToCompare.landArea.uomCode)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimEPA(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.epaRegionCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.epaRegionCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimGSA(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.gsaRegionCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.gsaRegionCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimMetroStat(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.metroStatisticalAreaCode)) {
      isDifference = true;
    } else if (this.rpimSite && code !== null && code !== undefined) {
      if (this.rpimSite.metroStatisticalAreaCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimDistrictCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.congressionalDistrictCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.congressionalDistrictCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimUrbanCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteRuralUrbanCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.siteRuralUrbanCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimLandArea(area) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteLandTotalAreaQuantity)) {
      isDifference = true;
    } else if (this.rpimSite && area) {
      if (this.rpimSite.siteLandTotalAreaQuantity !== area.toString()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimLandAreaUnitofMeasure(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteLandTotalAreaUnitOfMeasureCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.siteLandTotalAreaUnitOfMeasureCode !== code) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferencesWithRpimAddress(siteToCompare) {
    let isDifference = false;
    if (this.rpimSite) {
      if (siteToCompare.address && this.isDifferenceWithRpimStreetNumber(siteToCompare.address.streetNumber)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimStreetName(siteToCompare.address.streetName)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimStreetType(siteToCompare.address.streetTypeCode)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimStreetPostDirection(siteToCompare.address.directionCode)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimStreetUnitNumber(siteToCompare.address.unitNumber)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimSubdivisionCode(siteToCompare.address.primarySubdivisionCode)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimAddressType(siteToCompare.address.addressTypeCode)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimCityName(siteToCompare.address.city.name)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimCityCode(siteToCompare.address.city.code)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimCountyName(siteToCompare.address.county.name)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimCountyCode(siteToCompare.address.county.code)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimState(siteToCompare.address.state.name)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimPostalCode(siteToCompare.address.postalCode)) {
        isDifference = true;
      }
      if (siteToCompare.address && this.isDifferenceWithRpimLocationDirections(siteToCompare.address.locationDirections)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimLatitude(this.installationSiteService.getLocationCoordinate(0))) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimLongitude(this.installationSiteService.getLocationCoordinate(1))) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddresseeTitleName(address) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.addresseeTitleName)) {
      isDifference = true;
    } else if (this.rpimSite && address) {
      if (this.rpimSite.addresseeTitleName.toLowerCase() !== address.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimStreetNumber(number) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.addressStreetNumber)) {
      isDifference = true;
    } else if (this.rpimSite && number) {
      if (this.rpimSite.addressStreetNumber !== number.toString()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimStreetName(name) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.addressStreetName)) {
      isDifference = true;
    } else if (this.rpimSite && name) {
      if (this.rpimSite.addressStreetName.toLowerCase() !== name.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimStreetType(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.addressStreetTypeCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.addressStreetTypeCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimStreetPostDirection(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.addressStreetPostdirectionCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.addressStreetPostdirectionCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimStreetUnitNumber(number) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.addressUnitNumber)) {
      isDifference = true;
    } else if (this.rpimSite && number) {
      if (this.rpimSite.addressUnitNumber !== number.toString()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimSubdivisionCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.stateOrCountryPrimarySubdivisionCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.stateOrCountryPrimarySubdivisionCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddressType(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.addressTypeCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.addressTypeCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCityName(city) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.cityName)) {
      isDifference = true;
    } else if (this.rpimSite && city) {
      if (this.rpimSite.cityName.toLowerCase() !== city.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCityCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.cityCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.cityCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCountyName(county) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.countyName)) {
      isDifference = true;
    } else if (this.rpimSite && county) {
      if (this.rpimSite.countyName.toLowerCase() !== county.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCountyCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.countyCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.countyCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimState(state) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.stateName)) {
      isDifference = true;
    } else if (this.rpimSite && state) {
      if (this.rpimSite.stateName.toLowerCase() !== state.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCountry(country) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.countryName)) {
      isDifference = true;
    } else if (this.rpimSite && country) {
      if (this.rpimSite.countryName.toLowerCase() !== country.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCountryCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.countryCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.countryCode.toLowerCase() !== code.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimPostalCode(code) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.postalCode)) {
      isDifference = true;
    } else if (this.rpimSite && code) {
      if (this.rpimSite.postalCode !== code.toString()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimLocationDirections(directions) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.locationDirectionsText)) {
      isDifference = true;
    } else if (this.rpimSite && directions) {
      if (this.rpimSite.locationDirectionsText.toLowerCase() !== directions.toLowerCase()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimLatitude(latitude) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteLatitudeCoordinate)) {
      isDifference = true;
    } else if (this.rpimSite && latitude) {
      if (this.rpimSite.siteLatitudeCoordinate !== latitude) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimLongitude(longitude) {
    let isDifference = false;
    if (this.rpimSite && this.doesRpirDataContainError(this.rpimSite.siteLongitudeCoordinate)) {
      isDifference = true;
    } else if (this.rpimSite && longitude) {
      if (this.rpimSite.siteLongitudeCoordinate !== longitude) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public doesRpirDataContainError(data: string) {
    let containsError = false;
    if (data && data.toUpperCase() === this.RPIR_ERROR) {
      containsError = true;
    }
    return containsError;
  }

  public editSiteInformation() {
    this.loadOperationalStatuses();
    this.loadReportingComponents();
    this.loadCommandClaimants();
    this.loadEpaRegions();
    this.loadGsaRegions();
    this.loadRuralUrbanCodes();
    this.loadMeasurementUnits();
    this.siteEdit = new Site(this.installationSiteService.currentSite);
    this.selectedComponent = this.installationSiteService.currentSite.reportingComponentRef.code;
    this.selectedStatus = this.installationSiteService.currentSite.operationalStatusRef.code;
    this.selectedClaimant = (this.installationSiteService.currentSite.commandClaimantRef ? this.installationSiteService.currentSite.commandClaimantRef.code : null);
    if (!this.installationSiteService.currentSite.commandClaimantRef) {
      this.selectedCommandClaimant = new CommandClaimant();
    } else {
      this.selectedCommandClaimant.id = this.installationSiteService.currentSite.commandClaimantRef.id;
      this.selectedCommandClaimant.code = this.installationSiteService.currentSite.commandClaimantRef.code;
      this.selectedCommandClaimant.description = this.installationSiteService.currentSite.commandClaimantRef.description;
    }
    this.selectedEpaRegion = (this.installationSiteService.currentSite.epaRegionRef ? this.installationSiteService.currentSite.epaRegionRef.code : null);
    this.selectedGsaRegion = (this.installationSiteService.currentSite.gsaRegionRef ? this.installationSiteService.currentSite.gsaRegionRef.code : null);
    this.selectedRuralUrbanCode = this.installationSiteService.currentSite.ruralUrbanCode;
    this.selectedMetroArea.id = (this.installationSiteService.currentSite.metroStatisticalAreaRef ? this.installationSiteService.currentSite.metroStatisticalAreaRef.id : null);
    this.selectedMetroArea.code = (this.installationSiteService.currentSite.metroStatisticalAreaRef ? this.installationSiteService.currentSite.metroStatisticalAreaRef.code : null);
    this.selectedMetroArea.description = (this.installationSiteService.currentSite.metroStatisticalAreaRef ? this.installationSiteService.currentSite.metroStatisticalAreaRef.description : null);
    if (this.siteEdit.createdDate) {
      this.siteEdit.createdDate = new Date(this.siteEdit.createdDate.toString());
    }
    if (this.siteEdit.closedDate) {
      this.siteEdit.closedDate = new Date(this.siteEdit.closedDate.toString());
    }
    if (this.siteEdit.releaseDate) {
      this.siteEdit.releaseDate = new Date(this.siteEdit.releaseDate.toString());
    }
    this.saveSelectedInstall = this.selectedInstall;
    this.saveSelectedInstallation = new InstallationSiteOrganizationParent();
    this.saveSelectedInstallation.id = this.selectedInstallation.id;
    this.saveSelectedInstallation.label = this.selectedInstallation.label;
    this.saveSelectedInstallation.name = this.selectedInstallation.name;
    this.loadInstallations();
    this.editSite = true;
  }

  public editGeneralInformation() {
    this.panelDetailsCollapsed = false;
    this.editingGeneral = true;
    this.installationSiteService.editingAnySiteComponent = true;
    this.editSiteInformation();
  }

  public editRegionInformation() {
    this.panelRegionsCollapsed = false;
    this.editingRegion = true;
    this.installationSiteService.editingAnySiteComponent = true;
    this.editSiteInformation();
  }

  public editAddressInformation() {
    this.panelAddressCollapsed = false;
    this.editingAddress = true;
    this.installationSiteService.editingAnySiteComponent = true;
    this.editSiteInformation();
  }

  public cancelEditSiteInfo() {
    this.selectedInstall = this.saveSelectedInstall;
    this.selectedInstallation = new InstallationSiteOrganizationParent();
    this.selectedInstallation.id = this.saveSelectedInstallation.id;
    this.selectedInstallation.label = this.saveSelectedInstallation.label;
    this.selectedInstallation.name = this.saveSelectedInstallation.name;
    this.editSite = false;
  }

  public cancelGeneralInfoEdit() {
    this.cancelEditSiteInfo();
    this.editingGeneral = false;
    this.installationSiteService.editingAnySiteComponent = false;
  }

  public cancelRegionInfoEdit() {
    this.assignMetroArea();
    this.cancelEditSiteInfo();
    this.editingRegion = false;
    this.installationSiteService.editingAnySiteComponent = false;
  }

  public cancelAddressInfoEdit() {
    this.cancelEditSiteInfo();
    this.editingAddress = false;
    this.installationSiteService.editingAnySiteComponent = false;
  }

  public saveSite() {
    if (this.isValid()) {
      if (this.siteEdit.operationalStatusRef.code !== this.selectedStatus) {
        this.siteEdit.operationalStatusRef = this.getOperationalStatusRef(this.selectedStatus);
      }
      if (this.siteEdit.reportingComponentRef.code !== this.selectedComponent) {
        this.siteEdit.reportingComponentRef = this.getReportingComponentRef(this.selectedComponent);
      }
      if (this.selectedCommandClaimant && (this.siteEdit.commandClaimantRef.code !== this.selectedCommandClaimant.code)) {
        this.siteEdit.commandClaimantRef = this.getCommandClaimantRef(this.selectedCommandClaimant.code);
      }
      if (this.siteEdit.epaRegionRef.code !== this.selectedEpaRegion) {
        this.siteEdit.epaRegionRef = this.getEpaRegionRef(this.selectedEpaRegion);
      }
      if (this.siteEdit.gsaRegionRef.code !== this.selectedGsaRegion) {
        this.siteEdit.gsaRegionRef = this.getGsaRegionRef(this.selectedGsaRegion);
      }
      if (this.selectedMetroArea && (this.siteEdit.metroStatisticalAreaRef.id !== this.selectedMetroArea.id)) {
        this.siteEdit.metroStatisticalAreaRef = this.getMetroAreaRef(this.selectedMetroArea.id);
      }
      if (this.siteEdit.address.city.name !== this.installationSiteService.currentSite.address.city.name) {
        this.siteEdit.address.city.code = '';
      }
      if (this.siteEdit.address.state.name !== this.installationSiteService.currentSite.address.state.name) {
        this.siteEdit.address.state.code = '';
      }
      if (this.siteEdit.address.county.name !== this.installationSiteService.currentSite.address.county.name) {
        this.siteEdit.address.county.code = '';
      }
      if (this.siteEdit.address.country.name !== this.installationSiteService.currentSite.address.country.name) {
        this.siteEdit.address.country.code = '';
      }
      this.installationSiteApiService.updateSite(this.selectedInstallation.id, this.siteEdit).subscribe(updatedSite => {
        this.installationSiteService.currentSite = updatedSite;
        this.assignMetroArea();
        this.notificationService.successMsg('Site ' + this.installationSiteService.currentSite.name + ' has been saved');
        this.selectedInstall = this.selectedInstallation.name + ' - ' + this.selectedInstallation.label;
        this.saveSelectedInstall = this.selectedInstall;
        this.saveSelectedInstallation = new InstallationSiteOrganizationParent();
        this.saveSelectedInstallation.id = this.selectedInstallation.id;
        this.saveSelectedInstallation.label = this.selectedInstallation.label;
        this.saveSelectedInstallation.name = this.selectedInstallation.name;
        this.editSite = false;
        this.editingAddress = false;
        this.editingRegion = false;
        this.editingGeneral = false;
        this.installationSiteService.editingAnySiteComponent = false;
        this.installationSiteService.loadSites();
      });
    }
  }

  public createSite() {
    if (this.isValid()) {
      this.siteEdit.operationalStatusRef = this.getOperationalStatusRef(this.selectedStatus);
      this.siteEdit.reportingComponentRef = this.getReportingComponentRef(this.selectedComponent);
      this.siteEdit.commandClaimantRef = this.getCommandClaimantRef(this.selectedCommandClaimant.code);
      this.siteEdit.epaRegionRef = this.getEpaRegionRef(this.selectedEpaRegion);
      this.siteEdit.gsaRegionRef = this.getGsaRegionRef(this.selectedGsaRegion);
      this.siteEdit.metroStatisticalAreaRef = this.getMetroAreaRef(this.selectedMetroArea.id);
      this.siteEdit.address.city.code = '';
      this.siteEdit.address.state.code = '';
      this.siteEdit.address.county.code = '';
      this.siteEdit.address.country.code = '';
      this.installationSiteApiService.createSite(this.selectedInstallation.id, this.siteEdit).subscribe(createdSite => {
        this.installationSiteService.currentSite = createdSite;
        this.notificationService.successMsg('Site ' + this.installationSiteService.currentSite.name + ' has been created');
        this.installationSiteService.loadSites();
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITES);
      });
    }
  }

  private isValid() {
    let valid: boolean = false;
    if (!this.siteEdit.name) {
      this.notificationService.errorMsg('Name is required');
    } else if (!this.siteEdit.code) {
      this.notificationService.errorMsg('Code is required');
    } else if (!this.siteEdit.rpsuid) {
      this.notificationService.errorMsg('Site ID is required');
    } else if (!this.selectedStatus) {
      this.notificationService.errorMsg('Operational Status is required');
    } else if (!this.selectedInstall || !this.selectedInstallationIsValid()) {
      this.notificationService.errorMsg('Installation is required');
    } else if (!this.selectedComponent) {
      this.notificationService.errorMsg('Reporting Component is required');
    } else if (!this.selectedClaimant) {
      this.notificationService.errorMsg('Command Claimant is required');
    } else if (!this.siteEdit.createdDate) {
      this.notificationService.errorMsg('Site Creation Date is required');
    } else if (!this.installationSiteService.isDateValid(this.siteEdit.createdDate)) {
      this.notificationService.errorMsg('Site Creation Date must not be greater than the current date.');
    } else if (this.siteEdit.closedDate && !this.installationSiteService.isDateValid(this.siteEdit.closedDate)) {
      this.notificationService.errorMsg('Closed Date is not valid');
    } else if (this.siteEdit.releaseDate && !this.installationSiteService.isDateValid(this.siteEdit.releaseDate)) {
      this.notificationService.errorMsg('Release Date is not valid');
    } else if (this.siteEdit.landArea.value && this.siteEdit.landArea.value < 0) {
      this.notificationService.errorMsg('Land Area Value is not valid');
    } else if (this.siteEdit.landArea.value && this.siteEdit.landArea.value > 0 && !this.siteEdit.landArea.uomCode) {
      this.notificationService.errorMsg('Land Unit of Measure is not specified');
    } else if (this.selectedStatus === this.CLOSED_CODE && !this.installationSiteService.isCloseDateValid(this.siteEdit.createdDate, this.siteEdit.closedDate)) {
      this.notificationService.errorMsg('When Operational Status is Closed, The Close Date is required and must be greater than Site Creation Date');
    } else if (this.selectedStatus !== this.CLOSED_CODE && this.installationSiteService.isDateValid(this.siteEdit.closedDate)) {
      this.notificationService.errorMsg('Operational Status is not set to Closed.  The Close Date should be removed');
    } else if (!this.isLatitudeValid) {
      this.notificationService.errorMsg('Latitude Coordinate must be in the range -90 to 90');
    } else if (this.hasMoreThanGivenDecimalPlaces(this.MAX_DECIMAL_DIGITS, this.siteEdit.geoLocation.coordinates[0])) {
      this.notificationService.errorMsg('Latitude Coordinate must contain ' + this.MAX_DECIMAL_DIGITS_STRING + ' or fewer decimal places');
    } else if (!this.isLongitudeValid) {
      this.notificationService.errorMsg('Longitude Coordinate must be in the range -180 to 180');
    } else if (this.hasMoreThanGivenDecimalPlaces(this.MAX_DECIMAL_DIGITS, this.siteEdit.geoLocation.coordinates[1])) {
      this.notificationService.errorMsg('Longitude Coordinate must contain ' + this.MAX_DECIMAL_DIGITS_STRING + ' or fewer decimal places');
    } else {
      valid = true;
    }
    return valid;
  }

  private hasMoreThanGivenDecimalPlaces(maxDecimalPlaces: number, value: string) {
    let hasMoreThanMax: boolean = false;
    if (value !== null && value !== undefined && value.indexOf('.') > -1) {
      const decimals = value.split('.');
      if (decimals[1].length > maxDecimalPlaces) {
        hasMoreThanMax = true;
      }
    }
    return hasMoreThanMax;
  }
  public setRpirSiteName() {
    this.siteEdit.name = this.dmlesTitleCase.transform(this.rpimSite.siteName);
  }

  public setSitePrimaryToRpir() {
    if (this.rpimSite.sitePrimaryIndicator === 'Y') {
      this.siteEdit.isPrimary = true;
    }
    if (this.rpimSite.sitePrimaryIndicator === 'N') {
      this.siteEdit.isPrimary = false;
    }
  }

  public setSiteLeasedToRpir() {
    if (this.rpimSite.leasedSiteIndicator === 'Y') {
      this.siteEdit.isLeased = true;
    }
    if (this.rpimSite.leasedSiteIndicator === 'N') {
      this.siteEdit.isLeased = false;
    }
  }

  public setRpirSiteInstallation() {
    for (const inst of this.siteInstallationList) {
      if (inst.label === this.rpimSite.installationCode) {
        this.installationChanged(inst);
        break;
      }
    }
  }

  public setRpirSiteMetroArea() {
    if (this.rpimSite.metroStatisticalAreaCode) {
      for (const area of this.siteMetroAreaList) {
        if (area.code === this.rpimSite.metroStatisticalAreaCode) {
          this.metroAreaChanged(area);
          break;
        }
      }
    } else {
      this.metroAreaChanged(null);
    }
  }

  public setRpirSiteCommandClaimant() {
    if (this.rpimSite.siteCommandClaimantCode) {
      for (const com of this.siteCommandClaimantList) {
        if (com.code === this.rpimSite.siteCommandClaimantCode) {
          this.commandClaimantChanged(com);
          break;
        }
      }
    } else {
      this.commandClaimantChanged(null);
    }
  }

  public setSiteCreatedDateToRpir(): void {
    if (this.rpimSite.siteCreationDate) {
      const setDate = new Date(this.datePipe.transform(this.rpimSite.siteCreationDate, 'MM/dd/yyyy'));
      if (this.installationSiteService.isDateValid(setDate)) {
        this.siteEdit.createdDate = setDate;
      } else {
        this.siteEdit.createdDate = null;
      }
    } else if (this.rpimSite.siteCreationDate === undefined || this.rpimSite.siteCreationDate === null || this.rpimSite.siteCreationDate === '') {
      this.siteEdit.createdDate = null;
    }
  }

  public setSiteClosedDateToRpir(): void {
    if (this.rpimSite.siteCloseDate) {
      const setDate = new Date(this.datePipe.transform(this.rpimSite.siteCloseDate, 'MM/dd/yyyy'));
      if (this.installationSiteService.isDateValid(setDate)) {
        this.siteEdit.closedDate = setDate;
      } else {
        this.siteEdit.closedDate = null;
      }
    } else if (this.rpimSite.siteCloseDate === undefined || this.rpimSite.siteCloseDate === null || this.rpimSite.siteCloseDate === '') {
      this.siteEdit.closedDate = null;
    }
  }

  public setSiteReleaseDateToRpir(): void {
    if (this.rpimSite.siteReleaseDate) {
      const setDate = new Date(this.datePipe.transform(this.rpimSite.siteReleaseDate, 'MM/dd/yyyy'));
      if (this.installationSiteService.isDateValid(setDate)) {
        this.siteEdit.releaseDate = setDate;
      } else {
        this.siteEdit.releaseDate = null;
      }
    } else if (this.rpimSite.siteReleaseDate === undefined || this.rpimSite.siteReleaseDate === null || this.rpimSite.siteReleaseDate === '') {
      this.siteEdit.releaseDate = null;
    }
  }

  public setSiteCreatedDate(newValue?): void {
    this.siteEdit.createdDate = this.setSiteDate(newValue);
  }

  public setSiteClosedDate(newValue?): void {
    this.siteEdit.closedDate = this.setSiteDate(newValue);
  }

  public setSiteReleaseDate(newValue?): void {
    this.siteEdit.releaseDate = this.setSiteDate(newValue);
  }

  private setSiteDate(newValue?) {
    if (this.installationSiteService.isDateValid(newValue)) {
      return new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      return null;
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

  private getCommandClaimantRef(code: string) {
    const commandRef: CommandClaimantRef = new CommandClaimantRef();
    this.commandClaimants.forEach((command: CommandClaimant) => {
      if (command.code === code) {
        commandRef.id = command.id;
        commandRef.code = command.code;
        commandRef.description = command.description;
      }
    });
    return commandRef;
  }

  private getEpaRegionRef(code: string) {
    const epaRegionRef: EpaRegionRef = new EpaRegionRef();
    this.epaRegions.forEach((region: EpaRegion) => {
      if (region.code === code) {
        epaRegionRef.id = region.id;
        epaRegionRef.code = region.code;
        epaRegionRef.description = region.description;
      }
    });
    return epaRegionRef;
  }

  private getGsaRegionRef(code: string) {
    const gsaRegionRef: GsaRegionRef = new GsaRegionRef();
    this.gsaRegions.forEach((region: GsaRegion) => {
      if (region.code === code) {
        gsaRegionRef.id = region.id;
        gsaRegionRef.code = region.code;
        gsaRegionRef.description = region.description;
      }
    });
    return gsaRegionRef;
  }

  private getMetroAreaRef(id: string) {
    const metroAreaRef: MetroStatisticalAreaRef = new MetroStatisticalAreaRef();
    this.metroStatisticalAreas.forEach((area: MetroStatisticalArea) => {
      if (area.id === id) {
        metroAreaRef.id = area.id;
        metroAreaRef.code = area.code;
        metroAreaRef.description = area.description;
      }
    });
    return metroAreaRef;
  }

  public getRuralUrbanDescription(code: string) {
    if (code === 'R') {
      return 'Rural';
    } else if (code === 'U') {
      return 'Urban';
    } else {
      return '';
    }
  }

  private selectedInstallationIsValid() {
    if (this.selectedInstallation.id && this.selectedInstallation.name && this.selectedInstallation.label) {
      return true;
    } else {
      return false;
    }
  }

  public getLandUnitOfMeasure(code: string) {
    let description: string = '';
    if (this.measurementUnits) {
      for (const unit of this.measurementUnits) {
        if (unit.code === code) {
          description = unit.name;
          break;
        }
      }
    }
    return description;
  }

  public getAddressTypeDescription(code: string) {
    let description: string = '';
    if (this.addressTypeCodes) {
      for (const typeCode of this.addressTypeCodes) {
        if (typeCode.code === code) {
          description = typeCode.description;
          break;
        }
      }
    }
    return description;
  }

  public getAddressStreetTypeCode(code: string) {
    let title: string = '';
    if (this.addressStreetTypeCodes) {
      for (const typeCode of this.addressStreetTypeCodes) {
        if (typeCode.code === code) {
          title = typeCode.title;
          break;
        }
      }
    }
    return title;
  }

  public getAddressStreetDirectionCode(code: string) {
    let title: string = '';
    if (this.addressStreetPostDirectionCodes) {
      for (const typeCode of this.addressStreetPostDirectionCodes) {
        if (typeCode.code === code) {
          title = typeCode.title;
          break;
        }
      }
    }
    return title;
  }

  public loadFacilitiesAtSite() {
    this.areFacilitiesLoading = true;
    this.facilitiesAtSiteWrapperSettings.title = 'Facilities at ' + this.installationSiteService.currentSite.name;

    this.installationSiteService.siteFacilitiesLoadedSuccessfully = false;
    this.facilityApiService.getFacilitiesBySiteId(this.installationSiteService.currentSite.id).subscribe(facilities => {
      this.currentFacilities = facilities;
      this.installationSiteService.allFacilities = facilities;

      // we do this to work around apparent limitation of lc-data-wrapper using fields with a field.subfield format
      this.currentFacilities.forEach((record) => {
        const serviceAgency = !this.utilService.isNullOrEmpty(record.serviceAgencyCode) ?
          this.facilityService.serviceAgencies.find(serviceAgency => serviceAgency.code === record.serviceAgencyCode) : null;
        record['serviceAgencyName'] = serviceAgency ? serviceAgency.name : '';

        if (!record['unitOfMeasureValueFormatted']) {
          record['unitOfMeasureValueFormatted'] =
            (!this.utilService.isNullOrEmpty(record.primaryUnitOfMeasureValue) ?
              record.primaryUnitOfMeasureValue : '') + ' ' + (!this.utilService.isNullOrEmpty(record.primaryUnitOfMeasurEuomCode) ? record.primaryUnitOfMeasurEuomCode : '');
        }
        if (!record['primaryUnitOfMeasureValueFormatForSort']) {
          // account for null in sorting (sort null before zero)
          record['primaryUnitOfMeasureValueFormatForSort'] = !this.utilService.isNullOrEmpty(record.primaryUnitOfMeasureValue) ? record.primaryUnitOfMeasureValue : -1;
        }
      });

      if (this.facilitiesAtSiteWrapperComponent) {
        this.facilitiesAtSiteWrapperComponent.populateDataList(this.currentFacilities);
      }
      this.installationSiteService.siteFacilitiesLoadedSuccessfully = true;
    }, error => {
      this.installationSiteService.siteFacilitiesLoadedSuccessfully = false;
    }).add(() => {
      this.areFacilitiesLoading = false;
    });
  }

  public facilitiesDataDisplayUpdated(data: any): void {
    this.currentFacilities = data.length ? data : [];
  }

  public trackActiveFacility(index: number, facility: Facility) {
    return facility.id;
  }

  public selectFacility(facility: Facility): void {
    this.facilityService.defaultSelectedSiteOnFacilityManagementView = this.installationSiteService.currentSite;
    this.facilityService.selectedSiteOnFacilityManagementView = this.installationSiteService.currentSite;

    this.facilityApiService.getFacilityById(facility.id).subscribe(result => {
      this.facilityService.setSelectedFacility(result);
      if (this.facilityService.selectedFacility.categoryCodeId) {
        this.facilityService.determineRetrievedCategoryCode(this.facilityService.selectedFacility.categoryCodeId);
      }
      if (this.facilityService.selectedFacility.rpaDesignCategoryId) {
        this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityService.selectedFacility.rpaDesignCategoryId);
      }
      this.facilityService.selectActiveFacility(facility);
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_VIEW); // Details page
    });
  }

  private anyFacilitiesActive() {
    let anyActiveFound: number = 0;
    if (this.installationSiteService.allFacilities && this.installationSiteService.allFacilities.length > 0) {
      for (const facility of this.installationSiteService.allFacilities) {
        if (facility.isFacilityActive === true) {
          anyActiveFound++;
        }
      }
    }
    return anyActiveFound;
  }

  public checkSiteActiveInactive() {
    if (!this.newSite && this.canEditActiveFlag) {
      this.numberActiveFacilities = this.anyFacilitiesActive();
      if (this.numberActiveFacilities > 0) {
        this.siteHasActiveFacilitiesBox.showDialog();
      } else {
        this.confirmSiteIsActiveBox.showDialog();
      }
    }
  }

  public confirmSiteHasActiveFacilitiesBoxShown(action: string) {
    this.siteEdit.isRecordActive = this.installationSiteService.currentSite.isRecordActive;
    this.notificationService.infoMsg(this.installationSiteService.currentSite.name + ' has not been set to Inactive');
  }

  public confirmSiteInactive(action: string) {
    if (this.canEditActiveFlag && action === 'Yes') {
      if (this.installationSiteService.currentSite.isRecordActive) {
        this.installationSiteApiService.setSiteInActive(this.installationSiteService.currentSite.id).subscribe(site => {
          this.siteEdit.isRecordActive = site.isRecordActive;
          this.installationSiteService.currentSite.isRecordActive = site.isRecordActive;
          this.notificationService.successMsg('Site ' + this.installationSiteService.currentSite.name + ' has been set to Inactive');
          this.installationSiteService.loadSites();
        }, (errResponse: any) => {
          this.siteEdit.isRecordActive = this.installationSiteService.currentSite.isRecordActive;
        });
      } else {
        this.installationSiteApiService.setSiteActive(this.installationSiteService.currentSite.id).subscribe(site => {
          this.siteEdit.isRecordActive = site.isRecordActive;
          this.installationSiteService.currentSite.isRecordActive = site.isRecordActive;
          this.notificationService.successMsg('Site ' + this.installationSiteService.currentSite.name + ' has been set to Active');
          this.installationSiteService.loadSites();
        }, (errResponse: any) => {
          this.siteEdit.isRecordActive = this.installationSiteService.currentSite.isRecordActive;
        });
      }
      this.editingGeneral = false;
      this.installationSiteService.editingAnySiteComponent = false;
    } else {
      this.siteEdit.isRecordActive = this.installationSiteService.currentSite.isRecordActive;
    }
  }

  public checkSiteCode() {
    this.checkingSiteCode = true;
    this.codeCheckSuccess = null;
    this.codeCheckFailure = null;
    if (this.siteEdit.code === this.installationSiteService.currentSite.code) {
      this.codeCheckSuccess = 'The Code is assigned to this Site';
      this.checkingSiteCode = false;
    } else {
      this.installationSiteApiService.isSiteCodeUnique(this.siteEdit.code).subscribe(valid => {
        if (valid) {
          this.codeCheckSuccess = 'The Site Identifier (Service) is unique';
        } else {
          this.codeCheckFailure = 'The Site Identifier (Service) is not unique';
        }
      }).add(() => {
        this.checkingSiteCode = false;
      });
    }
  }

  public checkSiteId() {
    this.checkingSiteId = true;
    this.idCheckSuccess = null;
    this.idCheckFailure = null;
    if (this.siteEdit.rpsuid === this.installationSiteService.currentSite.rpsuid) {
      this.idCheckSuccess = 'The Site Unique Identifier is assigned to this Site';
      this.checkingSiteId = false;
    } else {
      this.installationSiteApiService.isSiteIdUnique(this.siteEdit.rpsuid).subscribe(valid => {
        if (valid) {
          this.idCheckSuccess = 'The Site Unique Identifier is unique';
        } else {
          this.idCheckFailure = 'The Site Unique Identifier is not unique';
        }
      }).add(() => {
        this.checkingSiteId = false;
      });
    }
  }

  public operationalStatusChanged() {
    if (this.selectedStatus === this.CLOSED_CODE) {
      if (this.installationSiteService.currentSite.operationalStatusRef.code === this.CLOSED_CODE) {
        // user is switching status in edit mode, put back the currently saved closed date
        this.siteEdit.closedDate = this.installationSiteService.currentSite.closedDate;
      } else {
        this.siteEdit.closedDate = null;
      }
    } else {
      if (this.newSite) {
        this.siteEdit.closedDate = null;
      } else {
        if (this.rpimSite && this.rpimSite.siteCloseDate) {
          this.setSiteClosedDateToRpir();
        } else {
          this.siteEdit.closedDate = null;
        }
      }
    }
  }

  public showCloseDate() {
    if (this.editingGeneral === false && this.installationSiteService.currentSite.operationalStatusRef.code === this.CLOSED_CODE) {
      return true;
    } else if (this.editingGeneral === true && this.selectedStatus === this.CLOSED_CODE) {
      return true;
    } else if (this.newSite === true && this.selectedStatus === this.CLOSED_CODE) {
      return true;
    } else {
      return false;
    }
  }

  public isRecordActive() {
    return this.siteEdit.isRecordActive;
  }

  public setLatitudeValid(valid: boolean) {
    this.isLatitudeValid = valid;
  }

  public setLongitudeValid(valid: boolean) {
    this.isLongitudeValid = valid;
  }

  public convertToString(value: any) {
    if (value !== null && value !== undefined) {
      return value.toString();
    } else {
      return '';
    }
  }

  public updateLandAreaValue(): void {
    this.siteEdit.landArea.value = +this.rpimSite.siteLandTotalAreaQuantity;
  }
}
