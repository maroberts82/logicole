import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {InvReturnComponent} from './inv-return.component';
import {InvReturnService} from './services/inv-return.service';
import {InvReturnApiService} from './services/inv-return-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';
import {InvReturnApiServiceMock} from './services/inv-return-api.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {InvReturnServiceMock} from './services/inv-return.service.mock';
import {HttpTestModule} from '@lc-test-modules';
import {LocationService} from '../services/location.service';
import {LocationServiceMock} from '../services/location.service.mock';

describe('InvReturnComponent', () => {
  let component: InvReturnComponent;
  let fixture: ComponentFixture<InvReturnComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule,
        BrowserAnimationsModule, HttpTestModule.forRoot()],
      declarations: [InvReturnComponent],
      providers: [
        LoggerService,
        {provide: InvReturnService, useClass: InvReturnServiceMock},
        {provide: InvReturnApiService, useClass: InvReturnApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LocationService, useClass: LocationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReturnComponent);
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
          logger.error(`${error}`);
        });
    }));
  });

});
