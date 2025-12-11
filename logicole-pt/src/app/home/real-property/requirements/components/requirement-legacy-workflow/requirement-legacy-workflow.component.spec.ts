import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {Requirement} from '../../models/requirement.model';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {RequirementLegacyWorkflowComponent} from './requirement-legacy-workflow.component';

describe('RequirementLegacyWorkflowComponent', () => {
  let component: RequirementLegacyWorkflowComponent;
  let fixture: ComponentFixture<RequirementLegacyWorkflowComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [RequirementLegacyWorkflowComponent],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementLegacyWorkflowComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    const requirement = new Requirement();
    requirement.legacyWorkflowHistories = [];
    component.requirement = requirement;
    component.displayData = [];
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});

