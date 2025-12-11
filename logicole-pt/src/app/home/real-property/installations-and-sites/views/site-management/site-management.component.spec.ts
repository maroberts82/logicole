import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {SiteManagementComponent} from './site-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {LcButtonComponent, LcMessageBoxComponent} from '@lc-common-components';
import {LcSiteDetailsComponent} from '../../components/site-details/lc-site-details.component';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {AuthoritativeDataApiService} from '../../../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../../../services/authoritative-data-api.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LoginService, NotificationService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';

describe('SiteManagementComponent', () => {
  let component: SiteManagementComponent;
  let fixture: ComponentFixture<SiteManagementComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function () {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function () {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        SiteManagementComponent,
        LcSiteDetailsComponent,
        LcElementCheckerDirective,
        LcMessageBoxComponent,
        LcButtonComponent,
      ],
      providers: [
        DatePipe, InstallationSiteService, AuthoritativeDataService, RealPropertyLookupService,
        LoggerService, PermissionService, UtilService, CurrencyPipe,
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const installationService = TestBed.inject(InstallationSiteApiService);
    spyOn(installationService, 'getAllSites').and.returnValue(of([]));
    const facilityService = TestBed.inject(FacilityApiService);
    spyOn(facilityService, 'getFacilitiesBySiteUid').and.returnValue(of([]));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(SiteManagementComponent);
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
