import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {RequirementExecutionMethodComponent} from './requirement-execution-method.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {RequirementLookupApiService} from '../../../../services/requirements-lookup-api.service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcButtonComponent, LcDataWrapperComponent, LcTextInputComponent} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {RequirementLookupApiServiceMock} from '../../../../services/requirements-lookup-api.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';

describe('RequirementExecutionMethodComponent', () => {
  let component: RequirementExecutionMethodComponent;
  let fixture: ComponentFixture<RequirementExecutionMethodComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        RequirementExecutionMethodComponent,
        LcElementCheckerDirective,
        LcDataWrapperComponent,
        LcButtonComponent,
        LcTextInputComponent
      ],
      providers: [
        LoggerService, RequirementLookupApiService,
        {provide: RequirementLookupApiService, useClass: RequirementLookupApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
    }));

    beforeEach(() => {
      fixture = TestBed.createComponent(RequirementExecutionMethodComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();
    });

    it('should create', () => {
      expect(component).toBeTruthy();
    });

    describe('Accessibility Tests', () => {
      it('should have a11y violations', waitForAsync(() => {
        const options: any = {rules: {'label': {enabled: false}}};

        a11yTests(fixture.nativeElement, options)
          .then((results) => {
            expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
          })
          .catch((error) => {
            loggerService.error(`${error}`);
          });
      }));
   });
});
