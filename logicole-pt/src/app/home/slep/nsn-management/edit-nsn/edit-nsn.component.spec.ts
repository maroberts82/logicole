import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EditNsnComponent} from './edit-nsn.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {ModalModule} from 'ngx-bootstrap/modal';
import {LcButtonComponent, LcCurrencyInputComponent, LcNumberInputComponent, LcTextAreaInputComponent, LcTextInputComponent, LcTypeaheadComponent} from '@lc-common-components';
import {NsnManagementApiService} from '../services/nsn-management-api.service';
import {NsnManagementStateService} from '../services/nsn-management-state.service';
import {SlepNsnStatusService} from '../../services/slep-nsn-status.service';
import {SlepApiService} from '../../services/slep-api.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {SlepUnsavedChangesService} from '../../services/slep-unsaved-changes.service';
import {UtilService} from '../../../../services/util.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {NsnManagementApiMockService} from '../services/nsn-management-api-mock.service';
import {LcSlepNsnInputComponent} from '../../components/lc-slep-nsn-input/lc-slep-nsn-input.component';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('EditNsnComponent', () => {
  let component: EditNsnComponent;
  let fixture: ComponentFixture<EditNsnComponent>;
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
        BsDatepickerModule.forRoot(),
        FormsModule,
        ModalModule.forRoot()
      ],
      declarations: [
        EditNsnComponent,
        LcButtonComponent,
        LcCurrencyInputComponent,
        LcNumberInputComponent,
        LcSlepNsnInputComponent,
        LcTextAreaInputComponent,
        LcTextInputComponent,
        LcTypeaheadComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        CurrencyPipe,
        DatePipe,
        LoggerService,
        NsnManagementStateService,
        SlepUnsavedChangesService,
        UtilService,
        SlepNsnStatusService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: NsnManagementApiService, useClass: NsnManagementApiMockService},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditNsnComponent);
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
