import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NetworkComponent} from './network.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcDataWrapperComponent, LcReadonlyLabelValueComponent} from '@lc-common-components';
import {NO_ERRORS_SCHEMA} from '@angular/core';

describe('NetworkComponent', () => {
  let component: NetworkComponent;
  let fixture: ComponentFixture<NetworkComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [
        NetworkComponent,
        LcReadonlyLabelValueComponent,
        LcDataWrapperComponent
      ],
      providers: [LoggerService],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NetworkComponent);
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
