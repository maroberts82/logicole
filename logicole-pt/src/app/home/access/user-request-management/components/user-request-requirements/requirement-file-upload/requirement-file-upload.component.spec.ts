import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementFileUploadComponent} from './requirement-file-upload.component';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcReadonlyLabelValueComponent, LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UserRequestApiService} from '../../../services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../../services/user-request-api.service.mock';
import {UserRequestManagementService} from '../../../services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../services/user-request-management-service.mock';
import {UserRequirement} from '../../../../models/user-requirement.model';
import {UserRequestParticipant} from '../../../models/user-request-participant.model';
import {UserProfileRef} from '../../../../../../models/user-profile-ref.model';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {UserRequestRequirementsService} from '../../../services/user-request-requirements.service';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';

describe('RequirementFileUploadComponent', () => {
  let component: RequirementFileUploadComponent;
  let fixture: ComponentFixture<RequirementFileUploadComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        RequirementFileUploadComponent,
        LcReadonlyLabelValueComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcTextAreaInputComponent,
        LcSwitchComponent
      ],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        UserRequestRequirementsService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementFileUploadComponent);
    component = fixture.componentInstance;
    component.index = 0;
    component.requirement = new UserRequirement();
    component.requirement.id = '0';
    component.requirement.requirementType = 'File Upload';
    component.requirement.name = 'Background Check Verification Document';
    component.requirement.completedDate = new Date();
    component.requirement.instructions = 'Please upload your signed Background Check Verification Document.';
    component.requirement.isAcknowledged = false;
    component.requirement.attachment = null;
    component.requirement.requiringParty = new UserRequestParticipant();
    component.requirement.requiringParty.participantType = 'Access Manager';
    component.requirement.requiringParty.userProfileRef = new UserProfileRef();
    component.requirement.requiringParty.userProfileRef.id = null;
    component.requirement.requiringParty.userProfileRef.fullName = 'fullname';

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
