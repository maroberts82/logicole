import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {ReceiptAttachmentsComponent} from './receipt-attachments.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {UtilService} from '../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {FileManagerService} from '../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../services/file-manager.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';

describe('ReceiptDetailAttachmentsComponent', () => {
/*  let component: ReceiptDetailAttachmentsComponent;
  let fixture: ComponentFixture<ReceiptDetailAttachmentsComponent>;*/
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot()
      ],
      declarations: [ ReceiptAttachmentsComponent ],
      providers: [
        LoggerService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

/*
  beforeEach(() => {
    fixture = TestBed.createComponent(ReceiptDetailAttachmentsComponent);
    component = fixture.componentInstance;
    component.requirement = new Requirement();
    fixture.detectChanges();
  });
*/

/*  it('should create', () => {
    expect(component).toBeTruthy();
  });*/

/*  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });*/
});
