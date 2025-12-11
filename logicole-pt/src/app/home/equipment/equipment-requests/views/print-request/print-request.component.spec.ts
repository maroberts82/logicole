import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PrintRequestComponent} from './print-request.component';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../services/request.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CurrentUserProfile} from '@lc-app-models';
import {LoginService, NotificationService} from '@lc-services/*';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {RequestApiService} from '../../services/request-api.service';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {SidePanelService} from '../../../../../services/side-panel.service';

describe('PrintRequestComponent', () => {
  let component: PrintRequestComponent;
  let fixture: ComponentFixture<PrintRequestComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [PrintRequestComponent],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(PrintRequestComponent);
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
