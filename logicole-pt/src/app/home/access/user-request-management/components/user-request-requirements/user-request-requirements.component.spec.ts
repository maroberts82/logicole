import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UserRequestRequirementsComponent} from './user-request-requirements.component';
import {LcButtonComponent} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {UserRequestManagementServiceMock} from '../../services/user-request-management-service.mock';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {UserRequestRequirementsService} from '../../services/user-request-requirements.service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {UserRequestApiService} from '../../services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../services/user-request-api.service.mock';

describe('UserRequestRequirementsComponent', () => {
  let component: UserRequestRequirementsComponent;
  let fixture: ComponentFixture<UserRequestRequirementsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        UserRequestRequirementsService
      ],
      declarations: [
        UserRequestRequirementsComponent,
        LcButtonComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestRequirementsComponent);
    component = fixture.componentInstance;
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
