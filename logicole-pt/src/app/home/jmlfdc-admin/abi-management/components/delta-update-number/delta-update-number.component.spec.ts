import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeltaUpdateNumberComponent} from './delta-update-number.component';
import {LcNumberInputComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {FormsModule} from '@angular/forms';

describe('DeltaUpdateNumberComponent', () => {
  let component: DeltaUpdateNumberComponent;
  let fixture: ComponentFixture<DeltaUpdateNumberComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        DeltaUpdateNumberComponent,
        LcNumberInputComponent
      ],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaUpdateNumberComponent);
    component = fixture.componentInstance;
    component.dunLabel = 'test';
    component.dunDeltaRecord = {test: 1};
    component.dunStagingRecord = {test: 2};
    component.dunPropertyName = 'test';
    component.dunSelectedRecord = {test: 1};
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
