import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementsPrioritizationComponent} from './requirements-prioritization.component';
import {FormsModule} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {LcDualListboxComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';

describe('RequirementsPrioritizationComponent', () => {
  let component: RequirementsPrioritizationComponent;
  let fixture: ComponentFixture<RequirementsPrioritizationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        DragDropModule
      ],
      declarations: [
        RequirementsPrioritizationComponent,
        LcElementCheckerDirective,
        LcDualListboxComponent
      ],
      providers: [
        LoggerService,
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementsPrioritizationComponent);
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
