import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MainComponent} from './main.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcReadonlyLabelValueComponent} from '@lc-common-components';

describe('MainComponent', () => {
  let component: MainComponent;
  let fixture: ComponentFixture<MainComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [
        MainComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [
        LoggerService
      ]
    });

    logger = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(MainComponent);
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
  }));
});
