import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UserRequestInfoComponent} from './user-request-info.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../services/services.module';
import {NavigationTestModule} from '@lc-test-modules';
import {UIRouterModule} from '@uirouter/angular';
import {SecurityCardComponent} from '../../components/security-card/security-card.component';
import {LoginService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {UserRequestManagementService} from '../../../home/access/user-request-management/services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../home/access/user-request-management/services/user-request-management-service.mock';

describe('UserRequestInfoComponent', () => {
  let component: UserRequestInfoComponent;
  let fixture: ComponentFixture<UserRequestInfoComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot(),
        NavigationTestModule.forRoot(),
        UIRouterModule.forRoot()
      ],
      declarations: [UserRequestInfoComponent, SecurityCardComponent],
      providers: [LoggerService,
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
    const loginService: LoginService = TestBed.inject(LoginService);
    loginService.securityAccepted = true;
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestInfoComponent);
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
