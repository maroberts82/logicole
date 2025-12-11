import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {InstallationSiteService} from '../../services/installation-site.service';
import {Site} from '../../models/site.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {PermissionService} from '../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'sites-management',
  templateUrl: './sites-management.component.html',
  styles: []
})
export class SitesManagementComponent implements OnInit, OnDestroy {

  @ViewChild('sitesWrapper', {static: true})
  public sitesWrapperComponent: LcDataWrapperComponent;
  public sitesWrapperSettings: LcDataWrapperSettings = {
    id: 'sitesWrapper',
    title: 'Sites',
    titleIcon: 'fas fa-map-marked-alt',
    dataFields: [
      {name: 'name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'code', label: 'Site Identifier (Service)', sortable: true, filterable: true, exportable: true},
      {name: 'rpsuid', label: 'Site Unique Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'createdDate', label: 'Site Creation Date', sortable: true, filterable: true, exportable: false},
      {name: 'createdDateFormatted', label: 'Site Creation Date', sortable: false, filterable: false, exportable: true},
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
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true
  };

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private viewSelectedSitesHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  public canShowViewSelectedSites: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  public sitesPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public installationSiteService: InstallationSiteService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {

  }

  public ngOnInit() {
    this.canShowAdvancedOptions();
    this.installationSiteService.sitesWrapperComponent = this.sitesWrapperComponent;
    this.installationSiteService.loadSites();
    this.subscribeToRefreshSiteManagementData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToNewSiteView(): void {
    this.installationSiteService.currentSite = new Site();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SITE);
  }

  public sitesAllDataUpdated(sites: Site[]): void {
    this.installationSiteService.allSiteList = sites.length ? sites : [];
  }

  public sitesDataDisplayUpdated(sites: Site[]): void {
    this.installationSiteService.currentSiteList = sites.length ? sites : [];
  }

  public trackActiveSite(index: number, site: Site): string {
    return site.id;
  }

  public activeSiteSelected(site: Site): void {
    this.installationSiteService.selectedSiteList = [];
    this.installationSiteService.currentSite = site;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'viewSelected':
        this.goToViewSelectedSites();
        break;
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.installationSiteService.allSiteList.length; i++) {
      this.installationSiteService.allSiteList[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.sitesWrapperComponent.populateDataList(this.installationSiteService.allSiteList);
  }

  private canShowAdvancedOptions(): void {
    this.canShowViewSelectedSites = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SITES_MANAGEMENT);

    if (this.canShowViewSelectedSites) {
      this.sitesWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;

    if (this.canShowViewSelectedSites) {
      this.addHeaderButton(this.viewSelectedSitesHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedSitesHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.sitesWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.sitesWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private goToViewSelectedSites(): void {
    this.installationSiteService.selectedSiteList = [];
    for (let i: number = 0; i < this.installationSiteService.allSiteList.length; i++) {
      const site: Site = this.installationSiteService.allSiteList[i];
      if (site.selected) {
        this.installationSiteService.selectedSiteList.push(site);
      }
    }
    if (this.installationSiteService.selectedSiteList.length > 0) {
      this.installationSiteService.currentSitePosition = 0;
      this.installationSiteService.currentSite = this.installationSiteService.selectedSiteList[this.installationSiteService.currentSitePosition];
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
    } else {
      this.notificationService.errorMsg('Please select at least one site.');
    }
  }

  private subscribeToRefreshSiteManagementData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.installationSiteService.refreshSiteManagementDataRequired$,
      this.installationSiteService.loadSites.bind(this)
    );
  }
}
