import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AddLotComponent} from './add-lot.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {LcButtonComponent, LcDateInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {SlepApiService} from '../../services/slep-api.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LotManagementStateService} from '../services/lot-management-state.service';
import {UtilService} from '../../../../services/util.service';
import {SlepNsnStatusService} from '../../services/slep-nsn-status.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {LotManagementApiMockService} from '../services/lot-management-api-mock.service';
import {LcSlepNdcInputComponent} from '../../components/lc-slep-ndc-input/lc-slep-ndc-input.component';
import {NsnManagementApiService} from '../../nsn-management/services/nsn-management-api.service';
import {NsnManagementApiMockService} from '../../nsn-management/services/nsn-management-api-mock.service';
import {SiteManagementApiService} from '../../site-management/services/site-management-api.service';
import {SiteManagementApiMockService} from '../../site-management/services/site-management-api-mock.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {LcDropdownComponent} from '../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';

describe('AddLotComponent', () => {
  let component: AddLotComponent;
  let fixture: ComponentFixture<AddLotComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BsDatepickerModule.forRoot(),
        FormsModule
      ],
      declarations: [
        AddLotComponent,
        LcButtonComponent,
        LcDateInputComponent,
        LcSlepNdcInputComponent,
        LcTextAreaInputComponent,
        LcTextInputComponent,
        LcDropdownComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        DatePipe,
        CurrencyPipe,
        LoggerService,
        LotManagementStateService,
        UtilService,
        SlepNsnStatusService,
        {provide: LotManagementApiService, useClass: LotManagementApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: NsnManagementApiService, useClass: NsnManagementApiMockService},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SiteManagementApiService, useClass: SiteManagementApiMockService},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddLotComponent);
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
