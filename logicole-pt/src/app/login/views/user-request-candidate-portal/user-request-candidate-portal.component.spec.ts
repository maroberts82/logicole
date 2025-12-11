import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UserRequestCandidatePortalComponent} from './user-request-candidate-portal.component';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../pipes/pipes.module';
import {AuthenticationService, LoggerService, NotificationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../services/core/authentication.service.mock';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UserRequestParticipantsListComponent} from '../../../home/access/user-request-management/components/user-request-participants-list/user-request-participants-list.component';
import {UserRequestApiServiceMock} from '../../../home/access/user-request-management/services/user-request-api.service.mock';
import {UserRequestApiService} from '../../../home/access/user-request-management/services/user-request-api.service';
import {UserRequestManagementService} from '../../../home/access/user-request-management/services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../home/access/user-request-management/services/user-request-management-service.mock';
import {RequirementFileUploadComponent} from '../../../home/access/user-request-management/components/user-request-requirements/requirement-file-upload/requirement-file-upload.component';
import {RequirementDocumentCompletionComponent} from '../../../home/access/user-request-management/components/user-request-requirements/requirement-document-completion/requirement-document-completion.component';
import {RequirementReviewAndAcknowledgeComponent} from '../../../home/access/user-request-management/components/user-request-requirements/requirement-review-and-acknowledge/requirement-review-and-acknowledge.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoaderService} from '../../../services/loader.service';
import {UserRequestRequirementsService} from '../../../home/access/user-request-management/services/user-request-requirements.service';
import {OrganizationApiService} from '../../../home/organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../home/organization/services/organization-api.service.mock';
import {HttpClientModule} from '@angular/common/http';

describe('UserRequestCandidatePortalComponent', () => {
  let component: UserRequestCandidatePortalComponent;
  let fixture: ComponentFixture<UserRequestCandidatePortalComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        HttpTestModule.forRoot(),
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [ UserRequestCandidatePortalComponent, UserRequestParticipantsListComponent,
        RequirementFileUploadComponent, RequirementDocumentCompletionComponent, RequirementReviewAndAcknowledgeComponent],
      providers: [
        CurrencyPipe, LoggerService, UtilService, UserRequestParticipantsListComponent, LoaderService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        UserRequestRequirementsService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
      loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestCandidatePortalComponent);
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
