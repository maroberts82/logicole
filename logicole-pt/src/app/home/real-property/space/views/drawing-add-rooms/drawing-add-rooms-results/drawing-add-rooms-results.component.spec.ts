import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {DrawingAddRoomsResultsComponent} from './drawing-add-rooms-results.component';
import {DrawingService} from '../../../../services/drawing.service';
import {DrawingServiceMock} from '../../../../services/drawing.service.mock';

describe('DrawingAddRoomsResultsComponent', () => {
  let component: DrawingAddRoomsResultsComponent;
  let fixture: ComponentFixture<DrawingAddRoomsResultsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [DrawingAddRoomsResultsComponent],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingAddRoomsResultsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {

      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
