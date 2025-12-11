import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ReviewComponent} from './review.component';
import {LoggerService} from '../../../../../services/logger';
import {FormsModule} from '@angular/forms';
import {ServicesModule} from '../../../../../services/services.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProcedureServiceMock} from '../../services/maintenance-procedure-service.mock';
import {MaintenanceProceduresApiService} from '../../services/maintenance-procedures-api.service';
import {MaintenanceProceduresApiServiceMock} from '../../services/maintenance-procedures-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('ReviewComponent', () => {
  let component: ReviewComponent;
  let fixture: ComponentFixture<ReviewComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ServicesModule,
        PipesModule,
        DirectivesModule
      ],
      declarations: [ReviewComponent],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReviewComponent);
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
