import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ChangeDetectorRef, NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginComponent} from './login.component';
import {LoggerService, LoginService, ProfileApiService} from '@lc-services/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ServicesModule} from '../../../services/services.module';
import {SecurityCardComponent} from '../../components/security-card/security-card.component';
import {ProfileApiServiceMock} from '../../../services/core/profile-api.service.mock';
import {ModalModule} from 'ngx-bootstrap/modal';
import {StorageService} from '../../../services/storage.service';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        ModalModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      providers: [
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        StorageService,
        ChangeDetectorRef
      ],
      declarations: [LoginComponent, SecurityCardComponent],
      schemas: [NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const loginService: LoginService = TestBed.inject(LoginService);
    loginService.securityAccepted = true;
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LoginComponent);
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
