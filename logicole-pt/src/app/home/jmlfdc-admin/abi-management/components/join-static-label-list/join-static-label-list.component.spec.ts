import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinStaticLabelListComponent} from './join-static-label-list.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('JoinStaticLabelListComponent', () => {
  let component: JoinStaticLabelListComponent;
  let fixture: ComponentFixture<JoinStaticLabelListComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      providers: [LoggerService],
      declarations: [JoinStaticLabelListComponent]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinStaticLabelListComponent);
    component = fixture.componentInstance;
    component.sllLabel = 'test';
    component.sllDestinationModel = {recordIdentifier: 'A', test: ['one']};
    component.sllPropertyName = 'test';
    component.sllSourceModelList = [{recordIdentifier: 'A', test: ['one']}, {recordIdentifier: 'B', test: ['two']}];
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
