import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeltaUpdateOverriddenFieldsComponent} from './delta-update-overridden-fields.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('DeltaUpdateOverriddenFieldsComponent', () => {
  let component: DeltaUpdateOverriddenFieldsComponent;
  let fixture: ComponentFixture<DeltaUpdateOverriddenFieldsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [DeltaUpdateOverriddenFieldsComponent],
      providers: [
        LoggerService
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaUpdateOverriddenFieldsComponent);
    component = fixture.componentInstance;
    component.duoFieldList = [
      {
        label: 'test',
        stagingValue: 'test value'
      }
    ];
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
