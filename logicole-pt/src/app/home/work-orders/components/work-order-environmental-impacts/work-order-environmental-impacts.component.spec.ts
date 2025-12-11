import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {LoginService, NotificationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {DirectivesModule} from '../../../../directives/directives.module';
import {WorkOrderEnvironmentalImpactsComponent} from './work-order-environmental-impacts.component';
import {WorkOrder} from '../../models/work-order.model';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('WorkOrderEnvironmentalImpactsComponent', () => {
  let component: WorkOrderEnvironmentalImpactsComponent;
  let fixture: ComponentFixture<WorkOrderEnvironmentalImpactsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        DirectivesModule,
        BrowserAnimationsModule
      ],
      declarations: [WorkOrderEnvironmentalImpactsComponent],
      providers: [
        LoggerService,
        WorkOrdersService,
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
      ],
      // schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderEnvironmentalImpactsComponent);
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
