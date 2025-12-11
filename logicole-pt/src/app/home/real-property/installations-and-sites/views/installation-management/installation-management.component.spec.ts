import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {InstallationManagementComponent} from './installation-management.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {LcButtonComponent, LcMessageBoxComponent} from '@lc-common-components';
import {LcInstallationDetailsComponent} from '../../components/installation-details/lc-installation-details.component';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DatePipe} from '@angular/common';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {InstallationSiteApiServiceMock} from '../../../services/installation-site-api.service.mock';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {AuthoritativeDataApiService} from '../../../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../../../services/authoritative-data-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';

describe('InstallationManagementComponent', () => {
  let component: InstallationManagementComponent;
  let fixture: ComponentFixture<InstallationManagementComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        InstallationManagementComponent,
        LcInstallationDetailsComponent,
        LcElementCheckerDirective,
        LcMessageBoxComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService,
        DatePipe,
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        AuthoritativeDataService,
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const installationService = TestBed.inject(InstallationSiteApiService);
    spyOn(installationService, 'getAllSites').and.returnValue(of([]));
    spyOn(installationService, 'getSitesForInstallation').and.returnValue(of([]));
  }));


  beforeEach(() => {
    fixture = TestBed.createComponent(InstallationManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
          .then((results) => {
            expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
          })
          .catch((error) => {
            loggerService.error(`${error}`);
          });
    }));
  });
});
