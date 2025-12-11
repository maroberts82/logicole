import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SoftwareComponent} from './software.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {HttpTestModule} from '@lc-test-modules';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcDataWrapperComponent} from '@lc-common-components';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';

describe('SoftwareComponent', () => {
  let component: SoftwareComponent;
  let fixture: ComponentFixture<SoftwareComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot()
      ],
      declarations: [
        SoftwareComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        ArraySortPipePipe,
        StringArrayCaseInsensitiveSortPipe
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SoftwareComponent);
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
