import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewSiteComponent} from './new-site.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {
  LcButtonComponent,
  LcDataWrapperComponent,
  LcDateInputComponent,
  LcLoadingIconComponent,
  LcMessageBoxComponent,
  LcNumberInputComponent,
  LcTextInputButtonInteractiveComponent,
  LcTextInputComponent,
  LcTextValueComponent
} from '@lc-common-components';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {LcSiteDetailsComponent} from '../../components/site-details/lc-site-details.component';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {AuthoritativeDataApiService} from '../../../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../../../services/authoritative-data-api.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {LcRpimDataCopyComponent} from '../../../components/lc-rpim-data-copy/lc-rpim-data-copy.component';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginService, NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {LcDropdownComponent} from '../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';

describe('NewSiteComponent', () => {
  let component: NewSiteComponent;
  let fixture: ComponentFixture<NewSiteComponent>;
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
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        NewSiteComponent,
        LcElementCheckerDirective,
        LcSiteDetailsComponent,
        LcButtonComponent,
        LcSwitchComponent,
        LcTextValueComponent,
        LcLoadingIconComponent,
        LcRpimDataCopyComponent,
        LcTextInputComponent,
        LcTextInputButtonInteractiveComponent,
        LcDateInputComponent,
        LcNumberInputComponent,
        LcDataWrapperComponent,
        LcMessageBoxComponent,
        LcDropdownComponent
      ],
      providers: [
        DatePipe, AuthoritativeDataService, FacilityService, RealPropertyLookupService,
        HttpClient, HttpHandler, LoggerService, UtilService, CurrencyPipe, PermissionService,
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewSiteComponent);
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
