import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {FrequencyComponent} from './frequency.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {MaintenanceProceduresApiServiceMock} from '../../../maintenance-procedures/services/maintenance-procedures-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('FrequencyComponent', () => {
  let component: FrequencyComponent;
  let fixture: ComponentFixture<FrequencyComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [ FrequencyComponent,
        LcButtonComponent,
        LcTextInputComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FrequencyComponent);
    component = fixture.componentInstance;
    component.lookupWrapperComponent.recordCount = 10;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
