import { Component, OnInit, ViewChild } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {PermissionService} from '../../../../../services/permission.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {NotificationService} from '@lc-services/*';
import {LcSiteDetailsComponent} from '../../components/site-details/lc-site-details.component';

@Component({
  selector: 'site-management',
  templateUrl: './site-management.component.html',
  styles: []
})
export class SiteManagementComponent implements OnInit {

  @ViewChild('siteHasFacilitiesBox', { static: true }) public siteHasFacilitiesBox: LcMessageBoxComponent;
  public siteHasFacilitiesBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('confirmSiteDeleteBox', { static: true }) public confirmSiteDeleteBox: LcMessageBoxComponent;
  public confirmSiteDeleteBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('siteDetails', {static: true}) public siteDetails: LcSiteDetailsComponent;

  public currentPage: number = 1;

  constructor(private logger: LoggerService,
              private installationSiteApiService: InstallationSiteApiService,
              public installationSiteService: InstallationSiteService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public permissionService: PermissionService) { }

  public ngOnInit() {
  }

  public confirmationDeleteSite() {
    if (this.installationSiteService.allFacilities.length > 0) {
      this.siteHasFacilitiesBox.showDialog();
    } else {
      this.confirmSiteDeleteBox.showDialog();
    }
  }

  public siteHasFacilitiesBoxShown(action: string) {
  }

  public deleteSite(action: string) {
    if (action === 'Yes') {
      this.installationSiteApiService.deleteSite(this.installationSiteService.currentSite.id).subscribe(result => {
        if (result) {
          this.notificationService.successMsg('Site ' + this.installationSiteService.currentSite.name + ' has been deleted');
        } else {
          this.notificationService.successMsg('Site ' + this.installationSiteService.currentSite.name + ' could not be deleted');
        }
        this.installationSiteService.loadSites();
        this.navigationService.back();
      });
    }
  }

  public goBack() {
    this.navigationService.back();
  }

  public currentSiteChanged(index: number): void {
    this.installationSiteService.currentSitePosition = index;
    this.installationSiteService.currentSite = this.installationSiteService.selectedSiteList[this.installationSiteService.currentSitePosition];
    this.siteDetails.loadFacilitiesAtSite();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
  }

  public isPaginationVisible(): boolean {
    return this.installationSiteService.selectedSiteList.length > 1
      && !this.installationSiteService.editingAnySiteComponent;
  }
}
