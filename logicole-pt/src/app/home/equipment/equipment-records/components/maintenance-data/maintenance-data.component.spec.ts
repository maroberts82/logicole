import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceDataComponent} from './maintenance-data.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcReadonlyLabelValueComponent} from '@lc-common-components';

describe('MaintenanceDataComponent', () => {
  let component: MaintenanceDataComponent;
  let fixture: ComponentFixture<MaintenanceDataComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [
        MaintenanceDataComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceDataComponent);
    component = fixture.componentInstance;
    component.currentEquipmentRecord = new EquipmentRecord();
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
  }), 10000);
});
