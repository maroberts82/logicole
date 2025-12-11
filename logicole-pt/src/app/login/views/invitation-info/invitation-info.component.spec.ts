import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {InvitationInfoComponent} from './invitation-info.component';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../services/services.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {SecurityCardComponent} from '../../components/security-card/security-card.component';
import {UIRouterModule} from '@uirouter/angular';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {LoginService} from '../../../services/core';

describe('InvitationInfoComponent', () => {
  let component: InvitationInfoComponent;
  let fixture: ComponentFixture<InvitationInfoComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        UIRouterModule.forRoot()
      ],
      declarations: [InvitationInfoComponent, SecurityCardComponent],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
    const loginService: LoginService = TestBed.inject(LoginService);
    loginService.securityAccepted = true;
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvitationInfoComponent);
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
