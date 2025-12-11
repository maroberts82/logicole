import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderLocationComponent} from './work-order-location.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../services/core';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {WorkOrdersService} from '../../services/work-orders.service';
import {SpaceApiService} from '../../../real-property/services/space-api.service';
import {SpaceApiServiceMock} from '../../../real-property/services/space-api.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {UtilService} from '../../../../services/util.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {HttpTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {DirectivesModule} from '../../../../directives/directives.module';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {WorkOrder} from '../../models/work-order.model';

describe('WorkOrderLocationComponent', () => {
  let component: WorkOrderLocationComponent;
  let fixture: ComponentFixture<WorkOrderLocationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        HttpTestModule.forRoot(),
        DirectivesModule
      ],
      declarations: [WorkOrderLocationComponent],
      providers: [
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderLocationComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, logger);
  }));
});
