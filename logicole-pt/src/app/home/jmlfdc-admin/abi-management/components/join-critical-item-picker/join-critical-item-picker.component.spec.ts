import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {JoinCriticalItemPickerComponent} from './join-critical-item-picker.component';
import {FormsModule} from '@angular/forms';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LcButtonComponent, LcSelectInputComponent} from '../../../../../common-components';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '../../../../../services/logger';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';
import {CriticalItemCategoryRef} from '../../models/critical-item-category-record.model';

describe('JoinCriticalItemPickerComponent', () => {
  let component: JoinCriticalItemPickerComponent;
  let fixture: ComponentFixture<JoinCriticalItemPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        JoinCriticalItemPickerComponent,
        LcSelectInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinCriticalItemPickerComponent);
    component = fixture.componentInstance;
    component.ddlId = 'test';
    component.ddlLabel = 'test';
    component.ddlValueList = [{text: 'A', value: 'B'}];
    component.ddlDestinationModel = new AbiCatalogStagingRecord();
    component.ddlDestinationModel.criticalItemCategoryRef = new CriticalItemCategoryRef();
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
