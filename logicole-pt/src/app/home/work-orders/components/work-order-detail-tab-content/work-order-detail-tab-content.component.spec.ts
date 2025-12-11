import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderDetailTabContentComponent} from './work-order-detail-tab-content.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {WorkOrderLocationComponent} from '../work-order-location/work-order-location.component';
import {WorkOrderStandardsComponent} from '../work-order-standards/work-order-standards.component';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {DirectivesModule} from '../../../../directives/directives.module';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {FileManagerService} from '../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../services/file-manager.service.mock';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../services/loader.service';
import {WorkOrderTagsComponent} from '../work-order-tags/work-order-tags.component';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {WorkOrder} from '../../models/work-order.model';

describe('WorkOrderDetailTabContentComponent', () => {
  let component: WorkOrderDetailTabContentComponent;
  let fixture: ComponentFixture<WorkOrderDetailTabContentComponent>;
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
      declarations: [
        WorkOrderDetailTabContentComponent,
        WorkOrderLocationComponent,
        WorkOrderStandardsComponent,
        WorkOrderTagsComponent
      ],
      providers: [
        LoggerService,
        PermissionService,
        HttpClient,
        HttpHandler,
        LoaderService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
      // schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderDetailTabContentComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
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
