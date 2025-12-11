import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {JoinCriticalItemLabelValueComponent} from './join-critical-item-label-value.component';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '../../../../../services/logger';
import {LcReadonlyLabelValueComponent} from '../../../../../common-components';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';

describe('JoinCriticalItemLabelValueComponent', () => {
  let component: JoinCriticalItemLabelValueComponent;
  let fixture: ComponentFixture<JoinCriticalItemLabelValueComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        JoinCriticalItemLabelValueComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinCriticalItemLabelValueComponent);
    component = fixture.componentInstance;
    component.slvLabel = 'test';
    component.slvDestinationModel = new AbiCatalogStagingRecord();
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
