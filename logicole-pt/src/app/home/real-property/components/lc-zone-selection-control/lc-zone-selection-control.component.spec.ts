import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcZoneSelectionControlComponent} from './lc-zone-selection-control.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {SpaceService} from '../../services/space.service';
import {SpaceServiceMock} from '../../services/space.service.mock';

describe('LcZoneSelectionControlComponent', () => {
  let component: LcZoneSelectionControlComponent;
  let fixture: ComponentFixture<LcZoneSelectionControlComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
      ],
      declarations: [
        LcZoneSelectionControlComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcZoneSelectionControlComponent);
    loggerService = TestBed.inject(LoggerService);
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
