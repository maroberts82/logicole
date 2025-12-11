import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {BulkUpdateLotComponent} from './bulk-update-lot.component';
import {LoggerService} from '@lc-logger-service';
import {LotManagementStateService} from '../services/lot-management-state.service';
import {FormsModule} from '@angular/forms';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../services/loader.service';
import {SlepApiService} from '../../services/slep-api.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {CommonComponentsModule, LcButtonComponent, LcSelectInputComponent} from '@lc-common-components';
import {LotManagementApiMockService} from '../services/lot-management-api-mock.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Transition} from '@uirouter/core';

describe('BulkUpdateLotComponent', () => {
  let component: BulkUpdateLotComponent;
  let fixture: ComponentFixture<BulkUpdateLotComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        HttpClientTestingModule
      ],
      declarations: [
        BulkUpdateLotComponent, LcButtonComponent, LcSelectInputComponent,
      ],
      providers: [
        LoggerService, LoaderService, LotManagementStateService,
        {provide: LotManagementApiService, useClass: LotManagementApiMockService},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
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
    fixture = TestBed.createComponent(BulkUpdateLotComponent);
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
