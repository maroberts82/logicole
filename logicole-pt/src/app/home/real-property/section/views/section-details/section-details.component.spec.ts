import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {SectionDetailsComponent} from './section-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {SectionService} from '../../../services/section.service';
import {SectionApiServiceMock} from '../../../services/section-api.service.mock';
import {SectionServiceMock} from '../../../services/section.service.mock';
import {SectionApiService} from '../../../services/section-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {Transition} from '@uirouter/core';

describe('SectionDetailsComponent', () => {
  let component: SectionDetailsComponent;
  let fixture: ComponentFixture<SectionDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        ReactiveFormsModule
      ],
      declarations: [
        SectionDetailsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService, StringArrayCaseInsensitiveSortPipe,
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: SectionApiService, useClass: SectionApiServiceMock},
        {provide: SectionService, useClass: SectionServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SectionDetailsComponent);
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
