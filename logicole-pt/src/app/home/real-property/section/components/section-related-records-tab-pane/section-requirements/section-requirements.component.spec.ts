import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {SectionRequirementsComponent} from './section-requirements.component';
import {SectionService} from '../../../../services/section.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SectionServiceMock} from '../../../../services/section.service.mock';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {FormsModule} from '@angular/forms';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('SectionRequirementsComponent', () => {
  let component: SectionRequirementsComponent;
  let fixture: ComponentFixture<SectionRequirementsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        SectionRequirementsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: SectionService, useClass: SectionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SectionRequirementsComponent);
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

