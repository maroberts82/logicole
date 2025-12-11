import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EditLotComponent} from './edit-lot.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {EditInventoryStateService} from '../../inventory-management/services/edit-inventory-state.service';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {ModalModule} from 'ngx-bootstrap/modal';
import {LcButtonComponent, LcDateInputComponent, LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {LotManagementStateService} from '../services/lot-management-state.service';
import {SlepApiService} from '../../services/slep-api.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {SlepUnsavedChangesService} from '../../services/slep-unsaved-changes.service';
import {UtilService} from '../../../../services/util.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {LotManagementApiMockService} from '../services/lot-management-api-mock.service';
import {LcSlepNdcInputComponent} from '../../components/lc-slep-ndc-input/lc-slep-ndc-input.component';
import {SiteManagementApiService} from '../../site-management/services/site-management-api.service';
import {SiteManagementApiMockService} from '../../site-management/services/site-management-api-mock.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {Transition} from '@uirouter/core';
import {PipesModule} from '../../../../pipes/pipes.module';
import {LcDropdownComponent} from '../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';

describe('EditLotComponent', () => {
  let component: EditLotComponent;
  let fixture: ComponentFixture<EditLotComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BsDatepickerModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        ModalModule.forRoot()
      ],
      declarations: [
        EditLotComponent,
        LcButtonComponent,
        LcDateInputComponent,
        LcSelectInputComponent,
        LcSlepNdcInputComponent,
        LcTextAreaInputComponent,
        LcTextInputComponent,
        LcDropdownComponent
      ],
      providers: [
        DatePipe, CurrencyPipe, EditInventoryStateService, LoggerService, LotManagementStateService, SlepUnsavedChangesService, UtilService,
        {provide: LotManagementApiService, useClass: LotManagementApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SiteManagementApiService, useClass: SiteManagementApiMockService},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
              return {slepLot: '123'};
            }
          }
        }
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditLotComponent);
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
