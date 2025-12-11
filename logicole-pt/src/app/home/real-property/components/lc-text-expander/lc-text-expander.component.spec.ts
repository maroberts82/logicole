import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcTextExpanderComponent} from './lc-text-expander.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';

describe('LcTextExpanderComponent', () => {
  let component: LcTextExpanderComponent;
  let fixture: ComponentFixture<LcTextExpanderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
      ],
      declarations: [
        LcTextExpanderComponent,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcTextExpanderComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.sectionId = 'testTextArea';
    component.label = 'Test Text Area';
    component.headerTitle = 'Test Header Title';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
