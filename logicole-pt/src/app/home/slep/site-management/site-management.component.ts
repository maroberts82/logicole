import {Component, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepApiService} from '../services/slep-api.service';
import {SiteManagementStateService} from './services/site-management-state.service';
import {SlepSite} from '../models/slep-site';
import {PermissionService} from '../../../services/permission.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {SiteManagementApiService} from './services/site-management-api.service';
import {Subject} from 'rxjs';
import {DatePipe} from '@angular/common';

@Component({
  selector: 'app-site-management',
  templateUrl: './site-management.component.html'
})
export class SlepSiteManagementComponent implements OnInit {

  public isLoading: boolean = false;
  public hasEditPermission: boolean;

  @ViewChild('siteManagementDataWrapperComponent')
  public siteManagementDataWrapperComponent: LcDataWrapperComponent;
  public siteManagementDataWrapperSettings: LcDataWrapperSettings = {
    id: 'siteManagementDataWrapper',
    title: 'Site Management',
    titleIcon: 'fas fa-map-marked-alt',
    dataFields: [
      {name: 'dodaacId', label: 'Site', filterable: true, sortable: true, exportable: true},
      {name: 'dodaacName', label: 'Site Name', filterable: true, sortable: true, exportable: true},
      {name: 'customerId', label: 'Service/Agency', filterable: true, sortable: true, exportable: true},
      {name: 'isActive', label: 'Is Active Site', filterable: true, sortable: true, exportable: true},
      {name: 'isLogicoleInventory', label: 'Is LogiCole Inventory', filterable: true, sortable: true, exportable: true},
      {name: 'attnToName', label: 'Attention To Name', filterable: true, sortable: true, exportable: true},
      {name: 'attnToPhoneNum', label: 'Attention To Phone Number', filterable: true, sortable: true, exportable: true},
      {name: 'attnToEmail', label: 'Attention To Email', filterable: true, sortable: true, exportable: true},
      {name: 'attnToAddress', label: 'Attention To Mailing Address', filterable: true, sortable: true, exportable: true},
      {name: 'updatedDate', label: 'Updated Date', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 20
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'dodaacId'
    },
    exportSettings: {
      columns: [
        {
          header: 'Site',
          fieldName: 'dodaacId'
        },
        {
          header: 'Site Name',
          fieldName: 'dodaacName'
        },
        {
          header: 'Service/Agency',
          fieldName: 'customerId'
        },
        {
          header: 'Is Active Site',
          fieldName: 'isActive'
        },
        {
          header: 'Is LogiCole Inventory',
          fieldName: 'isLogicoleInventory'
        },
        {
          header: 'Attention To Name',
          fieldName: 'attnToName'
        },
        {
          header: 'Attention To Phone Number',
          fieldName: 'attnToPhoneNum'
        },
        {
          header: 'Attention To Email',
          fieldName: 'attnToEmail'
        },
        {
          header: 'Attention To Mailing Address',
          fieldName: 'attnToAddress'
        },
        {
          header: 'Updated Date',
          fieldName: 'updatedDate'
        }
      ],
      fileName: 'slepSiteManagement'
    },
  };

  private addNewSiteHeaderButton: LcHeaderButton = {
    actionId: 'goToAddSiteButton',
    text: 'Add New Site',
    icon: 'fa-plus',
    tooltipSettings: {
      text: 'Click to add a new Site',
      placement: 'right',
      ariaLabel: 'Create a record for a new SLEP Site.'
    }
  };


  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private loggerService: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public siteManagementStateService: SiteManagementStateService,
              private siteManagementApiService: SiteManagementApiService,
              private slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.setPermissions();
    this.loadSites();
  }

  public loadSites(): void {

    this.isLoading = true;

    this.siteManagementStateService.allSites = [];
    this.siteManagementStateService.displayedSites = [];

    this.siteManagementApiService.getDoDAACList([], [], [])
      .pipe(
        finalize(() => { this.isLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(response => { this.processSitesResponse(response); }
      );
  }

  public allDataUpdatedSites(data: any): void {
    this.siteManagementStateService.allSites = data.length ? data : [];
  }

  public dataDisplayUpdatedSites(data: any): void {
    this.siteManagementStateService.displayedSites = data.length ? data : [];
  }

  public goToAddSite(): void {
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_ADD_SITE);
  }

  public goToEditSite(slepSite: SlepSite): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_EDIT_SITE, {'slepSite': slepSite});
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  private setPermissions() {
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.SLEP_SITE_MANAGE);
    if (this.hasEditPermission) {
      this.addHeaderButton(this.addNewSiteHeaderButton);
    }
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.siteManagementDataWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private processSitesResponse(response) {
    const datePipe = new DatePipe('en-US');

    const slepSites = response;
    for (let i = 0; i < slepSites.length; i++) {
      this.siteManagementStateService.allSites[i] = new SlepSite(slepSites[i]);
      this.siteManagementStateService.allSites[i].updatedDate = datePipe.transform(this.siteManagementStateService.allSites[i].updatedDate, 'yyyy-MM-dd');
    }
    if (this.siteManagementDataWrapperComponent) {
      this.siteManagementDataWrapperComponent.populateDataList(this.siteManagementStateService.allSites);
    }
  }
}
