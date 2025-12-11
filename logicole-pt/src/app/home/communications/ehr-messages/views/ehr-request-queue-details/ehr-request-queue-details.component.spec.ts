import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EhrRequestQueueDetailsComponent} from './ehr-request-queue-details.component';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {NotificationService} from '../../../../../services/core/index';
import {MainNavService} from '../../../../main-nav/main-nav.service';
import {LoggerService} from '../../../../../services/logger/index';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {LcDataWrapperComponent, LcLoadingIconComponent, LcReadonlyLabelValueComponent, LcTextAreaInputComponent} from '../../../../../common-components/index';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility/index';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {CommunicationsEhrApiService} from '../../services/communications-ehr-api.service';
import {CommunicationsEhrApiServiceMock} from '../../services/communications-ehr-api.service.mock';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {MainNavServiceMock} from '../../../../main-nav/main-nav.service.mock';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {UtilService} from '../../../../../services/util.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('EhrRequestQueueDetailsComponent', () => {
  let component: EhrRequestQueueDetailsComponent;
  let fixture: ComponentFixture<EhrRequestQueueDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        EhrRequestQueueDetailsComponent,
        LcElementCheckerDirective,
        LcReadonlyLabelValueComponent,
        LcDataWrapperComponent,
        LcLoadingIconComponent,
        LcTextAreaInputComponent,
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
    fixture = TestBed.createComponent(EhrRequestQueueDetailsComponent);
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
