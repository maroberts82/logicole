import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {WorkOrderAssignmentReworkCostsComponent} from './work-order-assignment-rework-costs.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../directives/directives.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Assignment} from '../../models/assignment.model';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {CostSummary} from '../../models/cost-summary.model';

describe('WorkOrderAssignmentReworkCostsComponent', () => {
  let component: WorkOrderAssignmentReworkCostsComponent;
  let fixture: ComponentFixture<WorkOrderAssignmentReworkCostsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [WorkOrderAssignmentReworkCostsComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderAssignmentReworkCostsComponent);
    component = fixture.componentInstance;
    component.assignment = new Assignment();
    component.assignment.totalAssignmentReworkLaborHours = 5;
    component.assignment.reworkCosts = new CostSummary({
      labor: 100, material: 200, parts: 100, total: 400
    });

    component.assignment.totalAssignmentQualityControlReworkLaborHours = 1;
    component.assignment.qualityAssuranceReworkCosts = new CostSummary({
      labor: 100, material: 200, parts: 100, total: 400
    });

    component.assignment.totalAssignmentQualityAssuranceReworkLaborHours = 1;
    component.assignment.qualityAssuranceReworkCosts = new CostSummary({
      labor: 100, material: 200, parts: 100, total: 400
    });

    component.assignment.totalAssignmentFinalAcceptanceReworkLaborHours = 1;
    component.assignment.finalAcceptanceReworkCosts = new CostSummary({
      labor: 100, material: 200, parts: 100, total: 400
    });

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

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
