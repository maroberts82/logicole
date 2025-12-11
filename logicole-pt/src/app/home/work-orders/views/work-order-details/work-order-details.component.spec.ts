import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderDetailsComponent} from './work-order-details.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {WorkOrderDetailHeaderComponent} from '../../components/work-order-detail-header/work-order-detail-header.component';
import {WorkOrderDetailTabContentComponent} from '../../components/work-order-detail-tab-content/work-order-detail-tab-content.component';
import {FileManagerService} from '../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../services/file-manager.service.mock';
import {WorkOrderCostAssignmentComponent} from '../../components/work-order-cost-assignment/work-order-cost-assignment.component';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HttpTestModule} from '@lc-test-modules';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrderManageComponent} from '../../components/work-order-manage/work-order-manage.component';
import {WorkOrderImpactsComponent} from '../../components/work-order-impacts/work-order-impacts.component';
import {WorkOrderCommentsComponent} from '../../components/work-order-comments/work-order-comments.component';
import {DirectivesModule} from '../../../../directives/directives.module';
import {Transition} from '@uirouter/core';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';

describe('WorkOrderDetailsComponent', () => {
  let component: WorkOrderDetailsComponent;
  let fixture: ComponentFixture<WorkOrderDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        HttpTestModule.forRoot(),
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [
        WorkOrderDetailsComponent,
        WorkOrderDetailHeaderComponent,
        WorkOrderDetailTabContentComponent,
        WorkOrderCostAssignmentComponent,
        WorkOrderManageComponent,
        WorkOrderImpactsComponent,
        WorkOrderCommentsComponent
      ],
      providers: [
        LoggerService,
        WorkOrdersService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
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
    fixture = TestBed.createComponent(WorkOrderDetailsComponent);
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
