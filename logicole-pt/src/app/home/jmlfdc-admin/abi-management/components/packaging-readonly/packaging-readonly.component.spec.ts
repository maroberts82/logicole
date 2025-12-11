import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PackagingReadonlyComponent} from './packaging-readonly.component';
import {LoggerService} from '@lc-logger-service';
import {LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('PackagingReadonlyComponent', () => {
  let component: PackagingReadonlyComponent;
  let fixture: ComponentFixture<PackagingReadonlyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        PackagingReadonlyComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingReadonlyComponent);
    component = fixture.componentInstance;
    component.spNetContentQuantityModel = 1;
    component.spNetContentTextModel = 'test';
    component.spPackagingModel = [];
    component.spPackagingDescriptionModel = 'test';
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
