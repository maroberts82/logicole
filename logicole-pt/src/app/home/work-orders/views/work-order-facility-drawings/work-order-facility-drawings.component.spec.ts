import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderFacilityDrawingsComponent} from './work-order-facility-drawings.component';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';

describe('WorkOrderFacilityDrawingsComponent', () => {
  let component: WorkOrderFacilityDrawingsComponent;
  let fixture: ComponentFixture<WorkOrderFacilityDrawingsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot()
      ],
      declarations: [WorkOrderFacilityDrawingsComponent],
      providers: [
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderFacilityDrawingsComponent);
    component = fixture.componentInstance;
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
