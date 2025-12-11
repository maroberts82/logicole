import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {FileManagerService} from '../../../services/file-manager.service';
import {AuthenticationService, LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AttachmentFilterPipe} from './lc-attachment-filter.pipe';
import {SectionFilterPipe} from './lc-section-filter.pipe';
import {PipesModule} from '../../../pipes/pipes.module';
import {FileManagerServiceMock} from '../../../services/file-manager.service.mock';
import {LcAttachmentsComponent} from './lc-attachments.component';
import {NgFileDropDirective, NgFileSelectDirective} from 'ngx-uploader';
import {AuthenticationServiceMock} from '../../../services/core/authentication.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';

describe('LcAttachmentsComponent', () => {
  let component: LcAttachmentsComponent;
  let fixture: ComponentFixture<LcAttachmentsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot()],
      declarations: [LcAttachmentsComponent, AttachmentFilterPipe, SectionFilterPipe, NgFileDropDirective, NgFileSelectDirective],
      providers: [
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcAttachmentsComponent);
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
          loggerService.error(`${error}`);
        });
    }));
  });
});
