import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinStaticLabelValueComponent} from './join-static-label-value.component';
import {LoggerService} from '@lc-logger-service';
import {LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('JoinStaticLabelValueComponent', () => {
  let component: JoinStaticLabelValueComponent;
  let fixture: ComponentFixture<JoinStaticLabelValueComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        JoinStaticLabelValueComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinStaticLabelValueComponent);
    component = fixture.componentInstance;
    component.slvLabel = 'test';
    component.slvDestinationModel = {recordIdentifier: 'A', test: 'one'};
    component.slvPropertyName = 'test';
    component.slvSourceModelList = [{recordIdentifier: 'A', test: 'one'}, {recordIdentifier: 'B', test: 'two'}];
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
