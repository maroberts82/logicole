import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinStaticObjectComponent} from './join-static-object.component';
import {LoggerService} from '@lc-logger-service';
import {LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('JoinStaticObjectComponent', () => {
  let component: JoinStaticObjectComponent;
  let fixture: ComponentFixture<JoinStaticObjectComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        JoinStaticObjectComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinStaticObjectComponent);
    component = fixture.componentInstance;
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
