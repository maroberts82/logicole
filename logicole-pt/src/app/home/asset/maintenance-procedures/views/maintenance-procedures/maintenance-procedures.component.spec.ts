import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceProceduresComponent} from './maintenance-procedures.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProcedureServiceMock} from '../../services/maintenance-procedure-service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MaintenanceProceduresApiService} from '../../services/maintenance-procedures-api.service';
import {MaintenanceProceduresApiServiceMock} from '../../services/maintenance-procedures-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {MaintenanceScheduleService} from '../../../maintenance-schedule/services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../../maintenance-schedule/services/maintenance-schedule.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {MaintenanceProcedureBulkUpdateServiceMock} from '../../services/maintenance-procedure-bulk-update.service.mock';
import {MaintenanceProcedureBulkUpdateService} from '../../services/maintenance-procedure-bulk-update.service';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';

describe('MaintenanceProceduresComponent', () => {
  let component: MaintenanceProceduresComponent;
  let fixture: ComponentFixture<MaintenanceProceduresComponent>;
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
        MaintenanceProceduresComponent
      ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: MaintenanceProcedureBulkUpdateService, useClass: MaintenanceProcedureBulkUpdateServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceProceduresComponent);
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
