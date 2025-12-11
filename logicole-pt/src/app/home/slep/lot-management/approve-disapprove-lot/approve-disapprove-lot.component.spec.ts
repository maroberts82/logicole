import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ApproveDisapproveLotComponent} from './approve-disapprove-lot.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcButtonComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {LotManagementStateService} from '../services/lot-management-state.service';
import {SlepApiService} from '../../services/slep-api.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {LotManagementApiMockService} from '../services/lot-management-api-mock.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';

describe('ApproveDisapproveLotComponent', () => {
  let component: ApproveDisapproveLotComponent;
  let fixture: ComponentFixture<ApproveDisapproveLotComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        ApproveDisapproveLotComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService, LotManagementStateService,
        {provide: LotManagementApiService, useClass: LotManagementApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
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
    fixture = TestBed.createComponent(ApproveDisapproveLotComponent);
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
