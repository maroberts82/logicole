import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ServiceRequestAttachmentsContentComponent} from './service-request-attachments-content.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {ServiceRequestService} from '../../services/service-request.service';
import {ServiceRequestServiceMock} from '../../services/service-request.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule} from '@lc-test-modules';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {LoginService, StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('ServiceRequestAttachmentsContentComponent', () => {
  let component: ServiceRequestAttachmentsContentComponent;
  let fixture: ComponentFixture<ServiceRequestAttachmentsContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        HttpTestModule.forRoot()
      ],
      declarations: [ServiceRequestAttachmentsContentComponent],
      providers: [
        LoggerService,
        {provide: ServiceRequestService, useClass: ServiceRequestServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ServiceRequestAttachmentsContentComponent);
    component = fixture.componentInstance;
    component.attachments = [];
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
