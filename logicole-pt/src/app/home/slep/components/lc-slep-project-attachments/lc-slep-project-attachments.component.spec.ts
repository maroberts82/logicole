import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService, LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {LcSlepProjectAttachmentsComponent} from './lc-slep-project-attachments.component';
import {ProjectManagementApiService} from '../../project-management/services/project-management-api.service';
import {ProjectManagementApiMockService} from '../../project-management/services/project-management-api-mock.service';
import {ProjectManagementStateService} from '../../project-management/services/project-management-state.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {FileManagerService} from '../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../services/file-manager.service.mock';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';

describe('LcSlepProjectAttachmentsComponent', () => {
  let component: LcSlepProjectAttachmentsComponent;
  let fixture: ComponentFixture<LcSlepProjectAttachmentsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule
      ],
      declarations: [
        LcSlepProjectAttachmentsComponent
      ],
      providers: [
        LoggerService, ProjectManagementStateService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProjectManagementApiService, useClass: ProjectManagementApiMockService},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock}
        ]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSlepProjectAttachmentsComponent);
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
