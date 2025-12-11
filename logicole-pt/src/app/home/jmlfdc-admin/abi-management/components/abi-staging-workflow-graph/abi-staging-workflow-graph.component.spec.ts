import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AbiStagingWorkflowGraphComponent} from './abi-staging-workflow-graph.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('AbiStagingWorkflowGraphComponent', () => {
  let component: AbiStagingWorkflowGraphComponent;
  let fixture: ComponentFixture<AbiStagingWorkflowGraphComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [AbiStagingWorkflowGraphComponent],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AbiStagingWorkflowGraphComponent);
    component = fixture.componentInstance;
    component.wfStatus = 'Incomplete';
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
