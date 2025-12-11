import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {SlepApiService} from '../../services/slep-api.service';
import {SlepSite} from '../../models/slep-site';
import {SiteManagementApiService} from '../services/site-management-api.service';
import {SiteManagementStateService} from '../services/site-management-state.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'app-add-site',
  templateUrl: './add-site.component.html'
})
export class AddSiteComponent implements OnInit {
  @ViewChild('addSiteForm', { static: true }) public addSiteForm: NgForm;

  public submitting: boolean = false;

  public slepSite: SlepSite = new SlepSite();

  constructor(private loggerService: LoggerService,
              private notificationService: NotificationService,
              private siteManagementApiService: SiteManagementApiService,
              private siteManagementStateService: SiteManagementStateService,
              public slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
  }

  public goToSiteManagement(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_SITE_MANAGEMENT, null, true);
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public submit(): void {
    if (this.isAddSiteFormValid()) {
      this.addSite();
    } else {
      this.submitting = false;
    }
  }

  private isAddSiteFormValid(): boolean {
    let isValid: boolean = false;
    const errorMessage = this.utilService.getFormValidationError(this.addSiteForm);

    if (errorMessage != null) {
      this.notificationService.errorMsgWithHtml(errorMessage);
    } else {
      isValid = true;
    }

    return isValid;
  }

  private addSite(): void {
    this.siteManagementApiService.addSite(this.slepSite).subscribe(() => {
      this.notificationService.successMsg('New Site has been submitted.');
      this.submitting = false;
      this.goToSiteManagement();
    }, () => {
      this.submitting = false;
    });
  }
}
