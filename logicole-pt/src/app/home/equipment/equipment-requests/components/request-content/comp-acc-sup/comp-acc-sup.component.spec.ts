import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CompAccSupComponent} from './comp-acc-sup.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {CurrentUserProfile} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';

describe('CompAccSupComponent', () => {
  let component: CompAccSupComponent;
  let fixture: ComponentFixture<CompAccSupComponent>;
  let logger: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [CompAccSupComponent],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CompAccSupComponent);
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
