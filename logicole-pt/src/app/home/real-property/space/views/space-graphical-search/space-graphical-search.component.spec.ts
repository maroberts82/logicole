import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceGraphicalSearchComponent} from './space-graphical-search.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {Transition} from '@uirouter/core';

describe('SpaceGraphicalSearchComponent', () => {
  let component: SpaceGraphicalSearchComponent;
  let fixture: ComponentFixture<SpaceGraphicalSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SpaceGraphicalSearchComponent,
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
    fixture = TestBed.createComponent(SpaceGraphicalSearchComponent);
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
