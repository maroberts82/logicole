import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {Transition} from '@uirouter/core';
import {SpaceOccupantGraphicalSearchComponent} from './space-occupant-graphical-search.component';

describe('SpaceOccupantGraphicalSearchComponent', () => {
  let component: SpaceOccupantGraphicalSearchComponent;
  let fixture: ComponentFixture<SpaceOccupantGraphicalSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SpaceOccupantGraphicalSearchComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceOccupantGraphicalSearchComponent);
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
