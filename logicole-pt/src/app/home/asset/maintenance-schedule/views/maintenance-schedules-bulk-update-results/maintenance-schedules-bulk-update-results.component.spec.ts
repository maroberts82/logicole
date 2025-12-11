import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceSchedulesBulkUpdateResultsComponent} from './maintenance-schedules-bulk-update-results.component';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {MaintenanceScheduleBulkUpdateService} from '../../services/maintenance-schedule-bulk-update.service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CurrencyPipe} from '@angular/common';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SkillRef} from '../../../maintenance-procedures/models/skill-ref.model';
import {ScheduleSummary} from '../../models/schedule-summary.model';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';

describe('MaintenanceSchedulesBulkUpdateResultsComponent', () => {
  let component: MaintenanceSchedulesBulkUpdateResultsComponent;
  let fixture: ComponentFixture<MaintenanceSchedulesBulkUpdateResultsComponent>;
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
      declarations: [MaintenanceSchedulesBulkUpdateResultsComponent],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
        MaintenanceScheduleBulkUpdateService,
        {provide: UtilService, useClass: UtilServiceMock},
        CurrencyPipe,
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
    const bulkUpdateService: MaintenanceScheduleBulkUpdateService = TestBed.inject(MaintenanceScheduleBulkUpdateService);
    bulkUpdateService.fieldToUpdate = bulkUpdateService.QUALITY_ASSURANCE_OPTION;
    bulkUpdateService.skillRef = new SkillRef();
    bulkUpdateService.schedules = [new ScheduleSummary({scheduleIdentifier: 'test schedule'})];
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceSchedulesBulkUpdateResultsComponent);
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
