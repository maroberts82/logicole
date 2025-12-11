import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrIncomingTrafficComponent} from './ehr-incoming-traffic.component';
import {LcButtonComponent, LcDataWrapperComponent, LcLoadingIconComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {MainNavService} from '../../../../main-nav/main-nav.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {CommunicationsEhrApiService} from '../../services/communications-ehr-api.service';
import {CommunicationsEhrApiServiceMock} from '../../services/communications-ehr-api.service.mock';
import {LcDateRangeInputComponent} from '../../../../../common-components/form-inputs/lc-date-range-input/lc-date-range-input.component';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MainNavServiceMock} from '../../../../main-nav/main-nav.service.mock';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {UtilService} from '../../../../../services/util.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('EhrIncomingTrafficComponent', () => {
  let component: EhrIncomingTrafficComponent;
  let fixture: ComponentFixture<EhrIncomingTrafficComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        EhrIncomingTrafficComponent,
        LcElementCheckerDirective,
        LcDateRangeInputComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcLoadingIconComponent,
        LcElementCheckerDirective
      ],
      providers: [
        DatePipe, LoggerService, CommunicationsEhrService, ArraySortPipePipe,
        StringArrayCaseInsensitiveSortPipe, UtilService, CurrencyPipe,
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: CommunicationsEhrApiService, useClass: CommunicationsEhrApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrIncomingTrafficComponent);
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
