import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {InstallationSiteService} from '../../services/installation-site.service';
import {LoggerService} from '@lc-logger-service';
import {Installation} from '../../models/installation.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {PermissionService} from '../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'installations-management',
  templateUrl: 'installations-management.component.html',
  styles: []
})
export class InstallationsManagementComponent implements OnInit, OnDestroy {

  @ViewChild('installationsWrapper', {static: true})
  public installationsWrapperComponent: LcDataWrapperComponent;
  public installationsWrapperSettings: LcDataWrapperSettings = {
    id: 'installationsWrapper',
    title: 'Installations',
    titleIcon: 'fas fa-map',
    dataFields: [
      {name: 'name', label: 'Installation Name', sortable: true, filterable: true, exportable: true},
      {name: 'code', label: 'Installation Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'createdDate', label: 'Installation Creation Date', sortable: true, filterable: true, exportable: false},
      {name: 'createdDateFormatted', label: 'Installation Creation Date', sortable: false, filterable: false, exportable: true},
      {name: 'operationalStatusFormatted', label: 'Operational Status', sortable: true, filterable: true, exportable: true},
      {name: 'reportingComponentRef.description', label: 'Reporting Component', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeNames', label: 'Responsible Organizations', sortable: false, filterable: false, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter Installations',
      ariaLabel: "Filter Installations"
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'installations',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true,
    headerButtons: []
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

  private viewSelectedInstallationsHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  public canShowAdvanced: boolean = false;
  public canShowViewSelectedInstallations: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  public installationsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public installationSiteService: InstallationSiteService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.canShowAdvancedOptions();
    this.installationSiteService.installationsWrapperComponent = this.installationsWrapperComponent;
    this.installationSiteService.loadInstallations();
    this.subscribeToRefreshInstallationManagementData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToNewInstallationView() {
    this.installationSiteService.currentInstallation = new Installation();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_INSTALLATION);
  }

  public installationsAllDataUpdated(installations: Installation[]): void {
    this.installationSiteService.allInstallationList = installations.length ? installations : [];
  }

  public installationsDataDisplayUpdated(installations: Installation[]): void {
    this.installationSiteService.currentInstallations = installations.length ? installations : [];
  }

  public trackActiveInstallation(index: number, installation: Installation) {
    return installation.id;
  }

  public activeInstallationSelected(installation: Installation): void {
    this.installationSiteService.currentInstallation = installation;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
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
        this.goToViewSelectedInstallations();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.installationSiteService.allInstallations.length; i++) {
      this.installationSiteService.allInstallations[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.installationsWrapperComponent.populateDataList(this.installationSiteService.allInstallations);
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;
    this.canShowViewSelectedInstallations = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_INSTALLATION_VIEW);

    if (this.canShowViewSelectedInstallations) {
      this.canShowAdvanced = true;
      this.installationsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;

    if (this.canShowViewSelectedInstallations) {
      this.addHeaderButton(this.viewSelectedInstallationsHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedInstallationsHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.installationsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.installationsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private goToViewSelectedInstallations() {
    this.installationSiteService.selectedInstallations = [];
    for (let i: number = 0; i < this.installationSiteService.allInstallations.length; i++) {
      const installation: Installation = this.installationSiteService.allInstallations[i];
      if (installation.selected) {
        this.installationSiteService.selectedInstallations.push(installation);
      }
    }
    if (this.installationSiteService.selectedInstallations.length > 0) {
      this.installationSiteService.currentInstallationPosition = 0;
      this.installationSiteService.currentInstallation = this.installationSiteService.selectedInstallations[this.installationSiteService.currentInstallationPosition];
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
    } else {
      this.notificationService.errorMsg('Please select at least one installation.');
    }
  }

  private subscribeToRefreshInstallationManagementData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.installationSiteService.refreshInstallationManagementDataRequired$,
      this.installationSiteService.loadInstallations.bind(this)
    );
  }
}
