import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EhrOutgoingStatusMessagesComponent} from './ehr-outgoing-status-messages.component';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {FormsModule} from '@angular/forms';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {MainNavService} from '../../../../main-nav/main-nav.service';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcDataWrapperComponent, LcLoadingIconComponent} from '@lc-common-components';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {NotificationService} from '@lc-services/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {CommunicationsEhrApiService} from '../../services/communications-ehr-api.service';
import {CommunicationsEhrApiServiceMock} from '../../services/communications-ehr-api.service.mock';
import {LcDateRangeInputComponent} from '../../../../../common-components/form-inputs/lc-date-range-input/lc-date-range-input.component';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {MainNavServiceMock} from '../../../../main-nav/main-nav.service.mock';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {UtilService} from '../../../../../services/util.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('EhrOutgoingStatusMessagesComponent', () => {
  let component: EhrOutgoingStatusMessagesComponent;
  let fixture: ComponentFixture<EhrOutgoingStatusMessagesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        EhrOutgoingStatusMessagesComponent,
        LcElementCheckerDirective,
        LcDateRangeInputComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcLoadingIconComponent,
        LcElementCheckerDirective
      ],
      providers: [
        DatePipe, LoggerService, CommunicationsEhrService,
        ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        UtilService, CurrencyPipe,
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
    fixture = TestBed.createComponent(EhrOutgoingStatusMessagesComponent);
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
