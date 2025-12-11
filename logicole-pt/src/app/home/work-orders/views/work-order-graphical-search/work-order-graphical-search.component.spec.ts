import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {Transition} from '@uirouter/core';
import {WorkOrderGraphicalSearchComponent} from './work-order-graphical-search.component';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';
import {PipesModule} from '../../../../pipes/pipes.module';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';

describe('WorkOrderGraphicalSearchComponent', () => {
  let component: WorkOrderGraphicalSearchComponent;
  let fixture: ComponentFixture<WorkOrderGraphicalSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        WorkOrderGraphicalSearchComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: Transition, useValue: { params: function () {} } }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderGraphicalSearchComponent);
    component = fixture.componentInstance;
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
