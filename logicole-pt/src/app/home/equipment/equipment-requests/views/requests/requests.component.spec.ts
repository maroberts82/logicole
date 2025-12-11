import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequestsComponent} from './requests.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {RequestApiService} from '../../services/request-api.service';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {RequestService} from '../../services/request.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';


describe('RequestsComponent', () => {
  let component: RequestsComponent;
  let fixture: ComponentFixture<RequestsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [RequestsComponent],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RequestsComponent);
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
  }), 10000);
});
