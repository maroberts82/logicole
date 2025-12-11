import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkLoadBulkUpdateConfirmComponent} from './work-load-bulk-update-confirm.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {WorkOrderBulkUpdateService} from '../../services/work-order-bulk-update.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {WorkLoadBulkUpdateService} from '../../services/work-load-bulk-update.service';
import {WorkLoadSummary} from '../../models/work-load-summary.model';

describe('WorkLoadBulkUpdateConfirmComponent', () => {
  let component: WorkLoadBulkUpdateConfirmComponent;
  let fixture: ComponentFixture<WorkLoadBulkUpdateConfirmComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [WorkLoadBulkUpdateConfirmComponent],
      providers: [
        LoggerService,
        WorkOrderBulkUpdateService,
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
    const workLoadBulkUpdateService: WorkLoadBulkUpdateService = TestBed.inject(WorkLoadBulkUpdateService);
    workLoadBulkUpdateService.workOrders = [new WorkLoadSummary()];
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkLoadBulkUpdateConfirmComponent);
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
