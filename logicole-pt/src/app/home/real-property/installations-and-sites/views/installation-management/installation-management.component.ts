import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {NotificationService} from '@lc-services/*';
import {LcInstallationDetailsComponent} from '../../components/installation-details/lc-installation-details.component';

@Component({
  selector: 'installation-management',
  templateUrl: './installation-management.component.html',
  styles: []
})
export class InstallationManagementComponent implements OnInit {

  @ViewChild('installationHasSitesBox', {static: true}) public installationHasSitesBox: LcMessageBoxComponent;
  public installationHasSitesBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('confirmInstallationDeleteBox', {static: true}) public confirmInstallationDeleteBox: LcMessageBoxComponent;
  public confirmInstallationDeleteBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('installationDetails', {static: true}) public installationDetails: LcInstallationDetailsComponent;

  public currentPage: number = 1;

  constructor(private logger: LoggerService, public installationSiteService: InstallationSiteService,
              public installationSiteApiService: InstallationSiteApiService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
  }

  public confirmationDeleteInstallation() {
    if (this.installationSiteService.countSitesForInstallation > 0) {
      this.installationHasSitesBox.showDialog();
    } else {
      this.confirmInstallationDeleteBox.showDialog();
    }
  }

  public installationHasSitesBoxShown(action: string) {
  }

  public deleteInstallation(action: string) {
    if (action === 'Yes') {
      this.installationSiteApiService.deleteInstallation(this.installationSiteService.currentInstallation.id).subscribe(result => {
        if (result) {
          this.notificationService.successMsg('Installation ' + this.installationSiteService.currentInstallation.name + ' has been deleted');
        } else {
          this.notificationService.successMsg('Installation ' + this.installationSiteService.currentInstallation.name + ' could not be deleted');
        }
        this.installationSiteService.loadInstallations();
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATIONS);
        this.navigationService.back();
      });
    }
  }

  public goBack() {
    this.navigationService.back();
  }

  public currentInstallationChanged(index: number): void {
    this.installationSiteService.currentInstallationPosition = index;
    this.installationSiteService.currentInstallation = this.installationSiteService.selectedInstallations[this.installationSiteService.currentInstallationPosition];
    this.installationDetails.loadSites();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
  }

  public isPaginationVisible(): boolean {
    return (this.installationSiteService?.selectedInstallations?.length || 0) > 1
      && !this.installationSiteService.editingAnyInstallationComponent;
  }
}
