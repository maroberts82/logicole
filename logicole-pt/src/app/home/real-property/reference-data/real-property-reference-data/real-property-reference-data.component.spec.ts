import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RealPropertyReferenceDataComponent} from './real-property-reference-data.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';

describe('RealPropertyReferenceDataComponent', () => {
  let component: RealPropertyReferenceDataComponent;
  let fixture: ComponentFixture<RealPropertyReferenceDataComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [
        LcElementCheckerDirective,
        RealPropertyReferenceDataComponent],
      providers: [LoggerService, SidePanelService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]

    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RealPropertyReferenceDataComponent);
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
