import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderSearchComponent} from './work-order-search.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PipesModule} from '../../../../pipes/pipes.module';
import {NotificationService, StateNavigationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {UtilService} from '../../../../services/util.service';
import {Transition} from '@uirouter/core';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {DirectivesModule} from '../../../../directives/directives.module';

describe('WorkOrderSearchComponent', () => {
  let component: WorkOrderSearchComponent;
  let fixture: ComponentFixture<WorkOrderSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [WorkOrderSearchComponent],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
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
    fixture = TestBed.createComponent(WorkOrderSearchComponent);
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
