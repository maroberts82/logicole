import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {FormsModule} from '@angular/forms';
import {RequirementEstimateComponent} from './requirement-estimate.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {RequirementsService} from '../../../services/requirements.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {RequirementLookupApiServiceMock} from '../../../services/requirements-lookup-api.service.mock';
import {RequirementLookupApiService} from '../../../services/requirements-lookup-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CurrencyPipe} from '@angular/common';
import {Requirement} from '../../models/requirement.model';

describe('RequirementEstimateComponent', () => {
  let component: RequirementEstimateComponent;
  let fixture: ComponentFixture<RequirementEstimateComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        RequirementEstimateComponent,
        LcElementCheckerDirective],
      providers: [
        CurrencyPipe,
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: RequirementLookupApiService, useClass: RequirementLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementEstimateComponent);
    component = fixture.componentInstance;
    component.requirement = new Requirement();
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
