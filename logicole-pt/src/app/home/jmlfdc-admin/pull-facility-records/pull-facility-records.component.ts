import {Component, OnInit, ViewChild} from '@angular/core';
import {UtilService} from '../../../services/util.service';
import {PullFacilityRecordsApiService} from './services/pull-facility-records-api.service';
import {DmlssSite} from './models/site.module';
import {NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {InstallationSiteService} from '../../real-property/services/installation-site.service';
import {Installation} from '../../real-property/models/installation.model';
import {Site} from '../../real-property/models/site.model';
import {FacilityService} from '../../real-property/services/facility.service';
import {FacilityApiService} from '../../real-property/services/facility-api.service';
import {Facility} from '../../real-property/models/facility.model';
import {FacilityDmlssSync} from '../../real-property/models/facility-dmlss-sync.model';
import {InstallationSiteApiService} from '../../real-property/services/installation-site-api.service';
import {SyncFacilityRecordsApiService} from './services/sync-facility-records-api.service';
import {FacilitySummary} from '../../real-property/models/facility-summary.model';
import {PermissionService} from '../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {FacilityMigrationContent} from './enums/facility-migration-content.enum';
import {DmlssFacility} from './models/dmlss-facility.module';

@Component({
  templateUrl: './pull-facility-records.component.html'
})
export class PullFacilityRecordsComponent implements OnInit {

  public activeTab: string;
  public dodaac: string;
  public dmlssFacilitySerial: string;
  public dodaacForFacility: string;
  private sites: DmlssSite[];
  private facilities: DmlssFacility[];
  public siteOptions: any[];
  public facilityOptions: any[];
  private loadData: boolean = true;
  private syncData: boolean = true;
  public loadFacilityData: boolean = true;
  public loadFacilityAttachments: boolean = true;

  @ViewChild('installationsWrapper', { static: true })
  public installationsWrapperComponent: LcDataWrapperComponent;
  public installationsWrapperSettings: LcDataWrapperSettings = {
    id: 'installationsWrapper',
    title: '1. Select an Installation',
    filterSettings: {
      fields: [
        'name',
        'code',
        'createdDateFormatted',
        'operationalStatusFormatted',
        'reportingComponentRef.description',
        'isRecordActiveFormatted',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Installation Name'},
        {name: 'code', label: 'Installation Identifier'},
        {name: '_metadata.createdDate', label: 'Installation Creation Date'},
        {name: 'operationalStatusFormatted', label: 'Operational Status'},
        {name: 'reportingComponentRef.description', label: 'Reporting Component'},
        {name: 'isRecordActiveFormatted', label: 'Record Status'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {header: 'Installation Name', fieldName: 'name'},
        {header: 'Installation Identifier', fieldName: 'code'},
        {header: 'Installation Creation Date', fieldName: 'createdDateFormatted'},
        {header: 'Operational Status', fieldName: 'operationalStatusFormatted'},
        {header: 'Reporting Component', fieldName: 'reportingComponentRef.description'},
        {header: 'Record Status', fieldName: 'isRecordActiveFormatted'},
      ],
      generateHeaders: true,
      fileName: 'installations',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showRefresh: true
  };

  @ViewChild('sitesWrapper', { static: true })
  public sitesWrapperComponent: LcDataWrapperComponent;
  public sitesWrapperSettings: LcDataWrapperSettings = {
    id: 'sitesWrapper',
    title: '2. Select a Site',
    filterSettings: {
      fields: [
        'name',
        'code',
        'rpsuid',
        'createdDateFormatted',
        'operationalStatusFormatted',
        'reportingComponentRef.description',
        'commandClaimantRef.description',
        'isRecordActiveFormatted',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Site Name'},
        {name: 'code', label: 'Site Identifier (Service)'},
        {name: 'rpsuid', label: 'Site Unique Identifier'},
        {name: '_metadata.createdDate', label: 'Site Creation Date'},
        {name: 'operationalStatusFormatted', label: 'Operational Status'},
        {name: 'reportingComponentRef.description', label: 'Reporting Component'},
        {name: 'commandClaimantRef.description', label: 'Command'},
        {name: 'isRecordActiveFormatted', label: 'Record Status'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {header: 'Site Name', fieldName: 'name'},
        {header: 'Site Identifier (Service)', fieldName: 'code'},
        {header: 'Site Unique Identifier', fieldName: 'rpsuid'},
        {header: 'Site Creation Date', fieldName: 'createdDateFormatted'},
        {header: 'Operational Status', fieldName: 'operationalStatusFormatted'},
        {header: 'Reporting Component', fieldName: 'reportingComponentRef.description'},
        {header: 'Command Code', fieldName: 'commandClaimantRef.description'},
        {header: 'Record Status', fieldName: 'isRecordActiveFormatted'}
      ],
      generateHeaders: true,
      fileName: 'sites',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showRefresh: true
  };

  @ViewChild('facilitiesWrapper', { static: true })
  public facilitiesWrapperComponent: LcDataWrapperComponent;
  public facilitiesWrapperSettings: LcDataWrapperSettings = {
    id: 'facilitiesWrapper',
    title: '3. Select a Facility',
    filterSettings: {
      fields: [
        'siteRef.name',
        'siteDodaac',
        'name',
        'facilityNumber',
        'facilityRpuid',
        'yearBuilt',
        'facilityType',
        'assetType',
        'constructionType',
        'commandClaimantCode',
      ],
      placeholder: 'Search...'
    },
    sortSettings: {
      sortFields: [
        {name: 'siteRef.name', label: 'Site Name'},
        {name: 'siteDodaac', label: 'Site DODAAC'},
        {name: 'name', label: 'Facility Name'},
        {name: 'facilityNumber', label: 'Facility Number'},
        {name: 'facilityRpuid', label: 'RPUID'},
        {name: 'yearBuilt', label: 'Date Built'},
        {name: 'facilityType', label: 'Facility Type'},
        {name: 'assetType', label: 'Asset Type'},
        {name: 'constructionType', label: 'Construction Type'},
        {name: 'commandClaimantCode', label: 'Command Code'},
        {name: 'isFacilityActive', label: 'Status'},
      ],
      sortDirection: '',
      defaultSortField: 'siteRef.name'
    },
    exportSettings: {
      columns: [
        {header: 'Site Name', fieldName: 'siteRef.name'},
        {header: 'Site DODAAC', fieldName: 'siteDodaac'},
        {header: 'Facility Name', fieldName: 'name'},
        {header: 'Facility Number', fieldName: 'facilityNumber'},
        {header: 'RPUID', fieldName: 'facilityRpuid'},
        {header: 'Date Built', fieldName: 'yearBuilt'},
        {header: 'Facility Type', fieldName: 'facilityType'},
        {header: 'Asset Type', fieldName: 'assetType'},
        {header: 'Construction Type', fieldName: 'constructionType'},
        {header: 'Command Code', fieldName: 'commandClaimantCode'},
        {header: 'Active', fieldName: 'isFacilityActive'},
      ],
      generateHeaders: true,
      fileName: 'facilities',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showRefresh: true
  };

  @ViewChild('facilitiesSyncWrapper', { static: true })
  public facilitiesSyncWrapperComponent: LcDataWrapperComponent;
  public facilitiesSyncWrapperSettings: LcDataWrapperSettings = {
    id: 'facilitiesSyncWrapper',
    title: 'Select a Facility to Re-submit and Sync',
    filterSettings: {
      fields: [
        'name',
        'facilityNumber',
        'siteName',
        'siteDodaac',
        'facilityType',
        'constructionType',
        'commandClaimantCode',
        'isFacilityActive',
        'lastDataSyncResponse.receivedDate',
        'lastDataSyncResponse.message',
      ],
      placeholder: 'Search...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Facility Name'},
        {name: 'facilityNumber', label: 'Facility Number'},
        {name: 'siteName', label: 'Site Name'},
        {name: 'siteDodaac', label: 'Site DODAAC'},
        {name: 'facilityType', label: 'Facility Type'},
        {name: 'constructionType', label: 'Construction Type'},
        {name: 'commandClaimantCode', label: 'Command Code'},
        {name: 'isFacilityActive', label: 'Status'},
        {name: 'lastDataSyncResponse.receivedDate', label: 'Received Date'},
        {name: 'lastDataSyncResponse.message', label: 'Fail Details'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {header: 'Facility Name', fieldName: 'name'},
        {header: 'Facility Number', fieldName: 'facilityNumber'},
        {header: 'Site Name', fieldName: 'siteName'},
        {header: 'Site DODAAC', fieldName: 'siteDodaac'},
        {header: 'Facility Type', fieldName: 'facilityType'},
        {header: 'Construction Type', fieldName: 'constructionType'},
        {header: 'Command Code', fieldName: 'commandClaimantCode'},
        {header: 'Active', fieldName: 'isFacilityActive'},
        {header: 'Received Date', fieldName: 'lastDataSyncResponse.receivedDate'},
        {header: 'Fail Details', fieldName: 'lastDataSyncResponse.message'},
      ],
      generateHeaders: true,
      fileName: 'unsynced facilities',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showRefresh: true
  };

  public facilityJson: any;
  public showJson: boolean = true;  /*to be modified*/
  public sitesForInstallation: Array<Site> = [];
  public currentFacilities: FacilitySummary[] = [];
  public updateCreateFilter: string = 'Update record in DMLSS';
  public unsyncedFacilities: FacilityDmlssSync[] = [];

  constructor(private pullFacilityRecordsApiService: PullFacilityRecordsApiService,
              private syncFacilityRecordsApiService: SyncFacilityRecordsApiService,
              public installationSiteService: InstallationSiteService,
              public installationSiteApiService: InstallationSiteApiService,
              public facilityService: FacilityService,
              public facilityApiService: FacilityApiService,
              public notificationService: NotificationService,
              private utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadFacilityDodaacs();
    this.loadFailedFacilitiesToDmlssSync();
    this.facilityService.selectedFacility = null;
    this.installationSiteService.installationsWrapperComponent = this.installationsWrapperComponent;
    this.installationSiteService.loadInstallations();
    this.installationSiteService.sitesWrapperComponent = this.sitesWrapperComponent;
    this.facilityService.facilitySummariesStatus = this.facilityService.ACTIVE;
    this.facilityService.facilitiesWrapperComponent = this.facilitiesWrapperComponent;
    this.facilityService.facilitiesSyncWrapperComponent = this.facilitiesSyncWrapperComponent;
    if (this.permissionService.checkElements(ElementConstants.PULL_FACILITY_RECORDS)) {
      this.activeTab = 'PullRecords';
    } else {
      this.activeTab = 'SendRecords';
    }
  }

  public loadFailedFacilitiesToDmlssSync(): void {
    this.syncFacilityRecordsApiService.getFailedFacilitiesToDmlssSync().subscribe(facilities => {
      this.unsyncedFacilities = facilities;
      this.loadReSyncFacilitiesTable();
    });
  }

  private loadReSyncFacilitiesTable() {
    if (this.facilitiesSyncWrapperComponent) {
      this.facilitiesSyncWrapperComponent.populateDataList(this.unsyncedFacilities);
    }
  }

  public setDodaac(dodaac: string) {
    this.dodaac = dodaac;
  }

  private loadFacilityDodaacs(): void {
    this.pullFacilityRecordsApiService.getSites().subscribe(sites => {
      this.sites = this.utilService.sortByName(sites, 'dodaac');
      this.siteOptions = this.sites.map(site => {
        return {
          text: site.dodaac + ' - ' + site.hostname + ': ' + site.ip,
          value: site.dodaac
        };
      });
    });
  }
  public getDmlssFacilitiesForDodaac(selectedDodaac: string): void {
    this.pullFacilityRecordsApiService.getDmlssFacilities(selectedDodaac).subscribe(facilities => {
      this.facilities = this.utilService.sortByName(facilities, 'facilityName');
      this.facilityOptions = this.facilities.map(facility => {
        return {
          text: facility.facilityName + ' - ' + facility.dmlssFacilitySerial,
          value: facility.dmlssFacilitySerial
        };
      });
    });
  }

  public getDmlssFacilityData() {
    let facilityContent = FacilityMigrationContent.BOTH;
    if (!this.loadFacilityData && !this.loadFacilityAttachments) {
      this.notificationService.warningMsg('Must select the facility content to load');
      return;
    } else if (!this.loadFacilityData && this.loadFacilityAttachments) {
      facilityContent = FacilityMigrationContent.FACILITY_ATTACHMENTS;
    } else if (this.loadFacilityData && !this.loadFacilityAttachments) {
      facilityContent = FacilityMigrationContent.FACILITY_DATA;
    }
    if (this.utilService.isNullOrEmpty(this.dodaac)) {
      this.notificationService.warningMsg('Must select the DoDAAC');
      return;
    }
    this.notificationService.successMsg('Started Facility Data load from ' + this.dodaac);
    if (this.dmlssFacilitySerial && this.dmlssFacilitySerial.length > 0) {
      this.pullFacilityRecordsApiService.loadDmlssFacilityFromDmlss(this.dodaac, this.dmlssFacilitySerial, facilityContent).subscribe(facilities => {
        this.loadData = false;
        this.notificationService.successMsg('Completed Facility Data load from ' + this.dodaac);
      });
    } else {
      this.pullFacilityRecordsApiService.loadDmlssRealFacility(this.dodaac, facilityContent).subscribe(facilities => {
        this.loadData = false;
        this.notificationService.successMsg('Completed Facility Data load from ' + this.dodaac);
      });
    }
  }

  public installationsDataDisplayUpdated(data: any): void {
    this.installationSiteService.currentInstallations = data.length ? data : [];
  }

  public trackActiveInstallation(index: number, installation: Installation) {
    return installation.id;
  }

  public activeInstallationSelected(installation: Installation): void {
    this.installationSiteService.currentInstallation = installation;
    this.installationSiteService.currentSites = null;
    this.facilityService.currentFacilitySummaries = null;
    this.facilityService.selectedFacility = null;
    this.facilityJson = null;
    this.loadSites();
  }

  public sitesDataDisplayUpdated(data: any): void {
    this.installationSiteService.currentSites = data.length ? data : [];
  }

  public trackActiveSite(index: number, site: Site) {
    return site.id;
  }

  public loadSites() {
    this.installationSiteService.areSitesLoading = true;
    this.installationSiteApiService.getSitesForInstallation(this.installationSiteService.currentInstallation.id).subscribe(sites => {
      this.sitesForInstallation = sites;
      this.installationSiteService.countSitesForInstallation = this.sitesForInstallation.length;
      if (this.sitesWrapperComponent) {
        this.sitesWrapperComponent.populateDataList(this.sitesForInstallation);
      }
      this.installationSiteService.sitesLoadedSuccessfully = true;
    }, error => {
      this.installationSiteService.countSitesForInstallation = 0;
      this.installationSiteService.sitesLoadedSuccessfully = false;
    }).add(() => {
      this.installationSiteService.areSitesLoading = false;
    });
  }

  public activeSiteSelected(site: Site): void {
    this.installationSiteService.currentSite = site;
    this.facilityService.currentFacilitySummaries = null;
    this.facilityService.selectedFacility = null;
    this.facilityJson = null;
    this.loadFacilitiesAtSite();
  }

  public facilitiesDataDisplayUpdated(data: any): void {
    this.facilityService.currentFacilitySummaries = data.length ? data : [];
  }

  public facilitiesSyncDataDisplayUpdated(data: any): void {
    this.unsyncedFacilities = data.length ? data : [];
  }

  public trackActiveFacility(index: number, facility: Facility) {
    return facility.id;
  }

  public loadFacilitiesAtSite() {
    this.facilityService.areFacilitiesLoading = true;
    this.installationSiteService.siteFacilitiesLoadedSuccessfully = false;
    this.facilityApiService.getFacilitiesBySiteUid(this.installationSiteService.currentSite.rpsuid).subscribe(facilities => {
      this.currentFacilities = facilities;
      this.installationSiteService.allFacilities = facilities;
      if (this.facilitiesWrapperComponent) {
        this.facilitiesWrapperComponent.populateDataList(this.currentFacilities);
      }
      this.installationSiteService.siteFacilitiesLoadedSuccessfully = true;
    }, error => {
      this.installationSiteService.siteFacilitiesLoadedSuccessfully = false;
    }).add(() => {
      this.facilityService.areFacilitiesLoading = false;
    });
  }

  public activeFacilitySummarySelected(facility: Facility): void {
    this.facilityJson = null;
    this.facilityApiService.getFacilityById(facility.id).subscribe(result => {
      this.facilityService.setSelectedFacility(result);
      this.facilityJson = JSON.stringify( result, null, '    ');
    });
  }

  public sendFacilityRecord() {
    if (this.isValid()) {
      if (this.updateCreateFilter === 'Create record in DMLSS') {
        this.notificationService.successMsg('Started Sync with DMLSS system ' + this.dodaacForFacility);
        this.syncFacilityRecordsApiService.createFacilityInDmlss(this.dodaacForFacility,
                                                                 this.facilityService.selectedFacility).subscribe(facility => {
          this.syncData = false;
          this.notificationService.successMsg('Update submitted to DMLSS system ' + this.dodaacForFacility);
        });
      } else {
        this.notificationService.successMsg('Started Sync with DMLSS system ' + this.dodaacForFacility);
        this.syncFacilityRecordsApiService.updateFacilityInDmlss(this.dodaacForFacility,
                                                                 this.facilityService.selectedFacility).subscribe(facility => {
          this.syncData = false;
          this.notificationService.successMsg('Update submitted to DMLSS system ' + this.dodaacForFacility);
        });
      }
      console.log('Sending to DMLSS');
    } else {
      console.log('Input missing, not sending to DMLSS');
    }
  }

  private isValid() {
    let valid: boolean = false;
    if (this.facilityService.selectedFacility === null) {
      this.notificationService.errorMsg('Please select a Facility');
    } else if (!this.dodaacForFacility) {
      this.notificationService.errorMsg('Please select a DMLSS DODAAC');
    // } else if (this.dodaacForFacility !== this.facilityService.selectedFacility.siteDodaac) {   // not sure if we should prevent this at this time, so commenting out
    //   this.notificationService.errorMsg('The selected DODAAC and the Facility DODAAC do not match');
    } else {
      valid = true;
    }
    return valid;
  }

  public syncSelectedFacility(facilityId: string): void {
    this.syncFacilityRecordsApiService.reSyncFacilityToDmlss(facilityId).subscribe(facility => {
      this.notificationService.successMsg('Facility Data Re-sync Initiated ' + facilityId);
    });
  }
}
