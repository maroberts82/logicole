import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {FormsModule} from '@angular/forms';
import {RequirementSpaceComponent} from './requirement-space.component';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {RequirementsService} from '../../../services/requirements.service';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcDualListboxComponent} from '@lc-common-components';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {Requirement} from '../../models/requirement.model';

describe('RequirementSpaceComponent', () => {
  let component: RequirementSpaceComponent;
  let fixture: ComponentFixture<RequirementSpaceComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        RequirementSpaceComponent,
        LcElementCheckerDirective,
        LcDualListboxComponent
      ],
      providers: [
        LoggerService,
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementSpaceComponent);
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
