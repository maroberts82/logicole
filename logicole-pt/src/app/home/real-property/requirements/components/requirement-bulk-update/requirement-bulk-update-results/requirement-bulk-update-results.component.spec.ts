import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {RequirementBulkUpdateResultsComponent} from './requirement-bulk-update-results.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {UtilService} from '../../../../../../services/util.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {RequirementsBulkUpdateService} from '../../../../services/requirements-bulk-update.service';
import {RequirementsBulkUpdateServiceMock} from '../../../../services/requirements-bulk-update.service.mock';
import {RequirementsService} from '../../../../services/requirements.service';
import {RequirementServiceMock} from '../../../../services/requirements.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('RequirementBulkUpdateResultsComponent', () => {
  let component: RequirementBulkUpdateResultsComponent;
  let fixture: ComponentFixture<RequirementBulkUpdateResultsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ RequirementBulkUpdateResultsComponent ],
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot()
      ],
      providers: [
        LoggerService,
        {provide: RequirementsBulkUpdateService, useClass: RequirementsBulkUpdateServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementBulkUpdateResultsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = { };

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
