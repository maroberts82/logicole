import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceSchedulesBulkUpdateConfirmComponent} from './maintenance-schedules-bulk-update-confirm.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MaintenanceScheduleBulkUpdateService} from '../../services/maintenance-schedule-bulk-update.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe} from '@angular/common';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {ScheduleSummary} from '../../models/schedule-summary.model';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';

describe('MaintenanceSchedulesBulkUpdateConfirmComponent', () => {
  let component: MaintenanceSchedulesBulkUpdateConfirmComponent;
  let fixture: ComponentFixture<MaintenanceSchedulesBulkUpdateConfirmComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [MaintenanceSchedulesBulkUpdateConfirmComponent],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
        MaintenanceScheduleBulkUpdateService,
        CurrencyPipe,
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
    const bulkUpdateService: MaintenanceScheduleBulkUpdateService = TestBed.inject(MaintenanceScheduleBulkUpdateService);
    bulkUpdateService.fieldToUpdate = bulkUpdateService.QUALITY_ASSURANCE_OPTION;
    bulkUpdateService.schedules = [new ScheduleSummary({scheduleIdentifier: 'test schedule'})];
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceSchedulesBulkUpdateConfirmComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, logger);
  }));
});
