import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {PermissionService} from '../../../../../../services/permission.service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {RequirementCommentsComponent} from './requirement-comments.component';
import {LoginService, NotificationService} from '../../../../../../services/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UserRequestApiService} from '../../../services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../../services/user-request-api.service.mock';
import {UserRequestManagementService} from '../../../services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../services/user-request-management-service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {UserRequirement} from '../../../../models/user-requirement.model';
import {UserRequestComment} from '../../../models/user-request-comment.model';

describe('RequirementCommentsComponent', () => {
  let component: RequirementCommentsComponent;
  let fixture: ComponentFixture<RequirementCommentsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [RequirementCommentsComponent],
      providers: [
        LoggerService, PermissionService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementCommentsComponent);
    component = fixture.componentInstance;
    component.requirement = new UserRequirement();
    component.requirement.comments = [new UserRequestComment()];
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
