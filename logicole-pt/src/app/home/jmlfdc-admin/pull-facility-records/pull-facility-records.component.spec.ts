import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {PullFacilityRecordsComponent} from './pull-facility-records.component';
import {NotificationService} from '@lc-services/*';
import {PullFacilityRecordsApiService} from './services/pull-facility-records-api.service';
import {PullFacilityRecordsApiServiceMock} from './services/pull-facility-records-api.service.mock';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {InstallationSiteService} from '../../real-property/services/installation-site.service';
import {InstallationSiteApiService} from '../../real-property/services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../real-property/services/installation-site.service.mock';
import {RealPropertyLookupApiService} from '../../real-property/services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../real-property/services/real-property-lookup-api.service.mock';
import {FacilityApiService} from '../../real-property/services/facility-api.service';
import {FacilityApiServiceMock} from '../../real-property/services/facility-api.service.mock';
import {FacilityService} from '../../real-property/services/facility.service';
import {FacilityServiceMock} from '../../real-property/services/facility.service.mock';
import {PipesModule} from '../../../pipes/pipes.module';
import {SyncFacilityRecordsApiService} from './services/sync-facility-records-api.service';
import {SyncFacilityRecordsApiServiceMock} from './services/sync-facility-records-api.service.mock';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('PullFacilityRecordsComponent', () => {
  let component: PullFacilityRecordsComponent;
  let fixture: ComponentFixture<PullFacilityRecordsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        PipesModule,
        BrowserAnimationsModule
      ],
      declarations: [
        PullFacilityRecordsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService, UtilService, CurrencyPipe, DatePipe,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PullFacilityRecordsApiService, useClass: PullFacilityRecordsApiServiceMock},
        {provide: SyncFacilityRecordsApiService, useClass: SyncFacilityRecordsApiServiceMock},
        InstallationSiteService,
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PullFacilityRecordsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
