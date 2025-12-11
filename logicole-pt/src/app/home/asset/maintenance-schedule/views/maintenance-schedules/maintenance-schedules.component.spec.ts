import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {MaintenanceSchedulesComponent} from './maintenance-schedules.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {MaintenanceProcedureService} from '../../../maintenance-procedures/services/maintenance-procedure.service';
import {MaintenanceProcedureServiceMock} from '../../../maintenance-procedures/services/maintenance-procedure-service.mock';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../services/maintenance-schedule.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MaintenanceScheduleBulkUpdateService} from '../../services/maintenance-schedule-bulk-update.service';
import {CurrencyPipe} from '@angular/common';
import {HttpTestModule} from '@lc-test-modules';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';

describe('MaintenanceSchedulesComponent', () => {
  let component: MaintenanceSchedulesComponent;
  let fixture: ComponentFixture<MaintenanceSchedulesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule,
        HttpTestModule.forRoot()
      ],
      declarations: [
        MaintenanceSchedulesComponent
      ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        MaintenanceScheduleBulkUpdateService,
        CurrencyPipe
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceSchedulesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, logger);
  }));
});
