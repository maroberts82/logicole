import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UpdatePkiDnComponent} from './update-pki-dn.component';
import {LoggerService, LoginService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SecurityCardComponent} from '../../components/security-card/security-card.component';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {ProfileApiServiceMock} from '../../../services/core/profile-api.service.mock';
import {UIRouterModule} from '@uirouter/angular';
import {CommonComponentsModule} from '@lc-common-components';

describe('UpdatePkiDnComponent', () => {
  let component: UpdatePkiDnComponent;
  let fixture: ComponentFixture<UpdatePkiDnComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        UIRouterModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [UpdatePkiDnComponent, SecurityCardComponent],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const loginService: LoginService = TestBed.inject(LoginService);
    loginService.securityAccepted = true;
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UpdatePkiDnComponent);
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
        loggerService.error(`${error}`);
      });
  }));
});
