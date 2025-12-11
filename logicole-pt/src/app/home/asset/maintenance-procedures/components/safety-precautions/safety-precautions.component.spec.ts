import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SafetyPrecautionsComponent} from './safety-precautions.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProcedureServiceMock} from '../../services/maintenance-procedure-service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {MaintenanceProcedure} from '../../models/maintenance-procedure.model';

describe('SafetyPrecautionsComponent', () => {
  let component: SafetyPrecautionsComponent;
  let fixture: ComponentFixture<SafetyPrecautionsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        FormsModule,
        DirectivesModule
      ],
      declarations: [SafetyPrecautionsComponent],
      providers: [LoggerService,
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SafetyPrecautionsComponent);
    component = fixture.componentInstance;
    component.procedure = new MaintenanceProcedure();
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
