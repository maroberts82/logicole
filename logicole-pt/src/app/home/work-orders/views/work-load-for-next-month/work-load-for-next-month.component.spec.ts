import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkLoadForNextMonthComponent} from './work-load-for-next-month.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {WorkLoadComponent} from '../../components/work-load/work-load.component';
import {SidePanelService} from '../../../../services/side-panel.service';
import {WorkOrderBulkUpdateService} from '../../services/work-order-bulk-update.service';
import {CurrencyPipe} from '@angular/common';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {NotificationService, StateNavigationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {Transition} from '@uirouter/core';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {WindowService} from '../../../../services/window.service';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('WorkLoadForNextMonthComponent', () => {
  let component: WorkLoadForNextMonthComponent;
  let fixture: ComponentFixture<WorkLoadForNextMonthComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [WorkLoadForNextMonthComponent, WorkLoadComponent],
      providers: [
        LoggerService,
        SidePanelService,
        WorkOrderBulkUpdateService,
        CurrencyPipe,
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkLoadForNextMonthComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});

