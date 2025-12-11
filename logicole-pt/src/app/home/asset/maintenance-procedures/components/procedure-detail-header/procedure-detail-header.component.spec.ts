import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule} from '@lc-test-modules';
import {LoggerService} from '@lc-logger-service';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProcedureServiceMock} from '../../services/maintenance-procedure-service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {ProcedureDetailHeaderComponent} from './procedure-detail-header.component';
import {MaintenanceProceduresApiService} from '../../services/maintenance-procedures-api.service';
import {RealPropertyLookupService} from '../../../../real-property/services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../../real-property/services/real-property-lookup.service.mock';
import {MaintenanceProceduresApiServiceMock} from '../../services/maintenance-procedures-api.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('ProcedureDetailHeaderComponent', () => {
  let component: ProcedureDetailHeaderComponent;
  let fixture: ComponentFixture<ProcedureDetailHeaderComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        FormsModule,
        DirectivesModule
      ],
      declarations: [ ProcedureDetailHeaderComponent ],
      providers: [
        LoggerService, CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcedureDetailHeaderComponent);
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
