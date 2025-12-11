import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementReviewAndAcknowledgeComponent} from './requirement-review-and-acknowledge.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcReadonlyLabelValueComponent, LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UserRequirement} from '../../../../models/user-requirement.model';
import {UserRequestParticipant} from '../../../models/user-request-participant.model';
import {UserProfileRef} from '../../../../../../models/user-profile-ref.model';
import {UserRequestApiService} from '../../../services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../../services/user-request-api.service.mock';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {UserRequestManagementService} from '../../../services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../services/user-request-management-service.mock';
import {UserRequestRequirementsService} from '../../../services/user-request-requirements.service';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';

describe('RequirementReviewAndAcknowledgeComponent', () => {
  let component: RequirementReviewAndAcknowledgeComponent;
  let fixture: ComponentFixture<RequirementReviewAndAcknowledgeComponent>;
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
        RequirementReviewAndAcknowledgeComponent,
        LcReadonlyLabelValueComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcTextAreaInputComponent,
        LcSwitchComponent
      ],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        UserRequestRequirementsService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementReviewAndAcknowledgeComponent);
    component = fixture.componentInstance;
    component.index = 0;
    component.requirement = new UserRequirement();
    component.requirement.id = '0';
    component.requirement.requirementType = 'Review and Acknowledge';
    component.requirement.name = 'Acceptable Use Policy';
    component.requirement.completedDate = new Date();
    component.requirement.instructions = 'Please read the statement and then acknowledge that you have read it.';
    component.requirement.isAcknowledged = false;
    component.requirement.attachment = null;
    component.requirement.acceptanceText = '';
    component.requirement.acceptanceUrl = 'www.google.com';
    component.requirement.supplyingParty = new UserRequestParticipant();
    component.requirement.supplyingParty.participantType = 'Access Manager';
    component.requirement.supplyingParty.userProfileRef = new UserProfileRef();
    component.requirement.supplyingParty.userProfileRef.id = null;
    component.requirement.supplyingParty.userProfileRef.fullName = 'fullname';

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
